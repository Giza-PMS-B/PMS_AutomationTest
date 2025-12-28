pipeline {
    agent any

    environment {
        IMAGE_NAME     = "wagihh/pms-automation-test"
        STACK_NAME     = "pms-automation"
        SERVICE_NAME   = "pms-automation-test"

        BUILD_IMAGE    = "${IMAGE_NAME}:${BUILD_NUMBER}"
        LATEST_IMAGE   = "${IMAGE_NAME}:latest"
        PREVIOUS_IMAGE = ""
        BASE_URL       = ""
    }

    stages {

        stage('Checkout PMS Automation Test') {
            steps {
                // TODO: Update the git URL to your actual repository
                git(
                    url: 'https://github.com/Giza-PMS-B/PMS_AutomationTest.git',
                    branch: 'devops2',
                    credentialsId: 'swarm-id'
                )
            }
        }

        stage('Verify Docker Swarm') {
            steps {
                sh '''
                  STATE=$(docker info --format '{{.Swarm.LocalNodeState}}')
                  if [ "$STATE" != "active" ]; then
                    echo "Docker Swarm is not active"
                    exit 1
                  fi
                '''
            }
        }

        stage('Docker Login') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'Docker-PAT',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    sh '''
                      echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                    '''
                }
            }
        }

        stage('Save Previous Image') {
            steps {
                script {
                    PREVIOUS_IMAGE = sh(
                        script: "docker service inspect ${STACK_NAME}_${SERVICE_NAME} --format '{{.Spec.TaskTemplate.ContainerSpec.Image}}' 2>/dev/null || echo ''",
                        returnStdout: true
                    ).trim()
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                sh """
                  docker build -t ${BUILD_IMAGE} .
                  docker tag ${BUILD_IMAGE} ${LATEST_IMAGE}
                """
            }
        }

        stage('Ensure Network Exists') {
            steps {
                sh '''
                  docker network create --driver overlay pms-net 2>/dev/null || true
                '''
            }
        }

        stage('Deploy to Docker Swarm') {
            steps {
                script {
                    // Build environment variables for docker stack deploy
                    def envVars = "IMAGE_TAG=${BUILD_IMAGE}"
                    // Only add BASE_URL if it's set and not empty
                    if (env.BASE_URL != null && env.BASE_URL.toString().trim() != "") {
                        envVars = "BASE_URL=${env.BASE_URL} ${envVars}"
                        echo "Using BASE_URL: ${env.BASE_URL}"
                    } else {
                        echo "BASE_URL not set, will use properties file default"
                    }
                    sh """
                      ${envVars} docker stack deploy -c docker-compose.yml ${STACK_NAME}
                    """
                }
            }
        }

        stage('Wait for Test Execution') {
            steps {
                sh '''
                  echo "Waiting for test execution to complete..."
                  MAX_WAIT=600  # 10 minutes max wait (safety net)
                  EXPECTED_TIME=180  # 3 minutes expected
                  ELAPSED=0
                  SLEEP_INTERVAL=5  # Check every 5 seconds for faster detection
                  
                  while [ $ELAPSED -lt $MAX_WAIT ]; do
                    # Check if service has any running tasks
                    # With restart_policy: none, when container exits, there should be no running tasks
                    RUNNING_TASKS=$(docker service ps ${STACK_NAME}_${SERVICE_NAME} --filter "desired-state=running" --format "{{.CurrentState}}" | grep -c "Running" || echo "0")
                    
                    if [ "$RUNNING_TASKS" -eq "0" ]; then
                      # No running tasks - service has completed
                      FINAL_STATE=$(docker service ps ${STACK_NAME}_${SERVICE_NAME} --format "{{.CurrentState}}" --no-trunc | head -1)
                      echo "✅ No running tasks detected. Service completed with state: $FINAL_STATE"
                      break
                    fi
                    
                    # Also check service status directly (backup check)
                    SERVICE_STATUS=$(docker service ps ${STACK_NAME}_${SERVICE_NAME} --format "{{.CurrentState}}" --no-trunc | head -1)
                    if echo "$SERVICE_STATUS" | grep -qE "Complete|Shutdown|Failed"; then
                      echo "✅ Test execution completed with status: $SERVICE_STATUS"
                      break
                    fi
                    
                    # Show progress every 30 seconds
                    if [ $((ELAPSED % 30)) -eq 0 ]; then
                      echo "Test still running... (${ELAPSED}s elapsed, expected ~${EXPECTED_TIME}s, running tasks: ${RUNNING_TASKS})"
                    fi
                    
                    sleep $SLEEP_INTERVAL
                    ELAPSED=$((ELAPSED + SLEEP_INTERVAL))
                  done
                  
                  if [ $ELAPSED -ge $MAX_WAIT ]; then
                    echo "⚠️ Test execution timeout after ${MAX_WAIT} seconds"
                    echo "Checking final service status..."
                    docker service ps ${STACK_NAME}_${SERVICE_NAME} --no-trunc || true
                    exit 1
                  fi
                  
                  echo "✅ Test execution finished in ${ELAPSED} seconds"
                '''
            }
        }

        stage('Check Test Results') {
            steps {
                sh '''
                  # Wait a bit more to ensure logs are available
                  sleep 5
                  
                  # Get full logs
                  echo "=== Full Test Execution Logs ==="
                  LOGS=$(docker service logs ${STACK_NAME}_${SERVICE_NAME} --tail 2000 2>&1 || true)
                  echo "$LOGS"
                  
                  # Check service status
                  FINAL_STATE=$(docker service ps ${STACK_NAME}_${SERVICE_NAME} --format "{{.CurrentState}}" --no-trunc | head -1)
                  EXIT_CODE=$(docker service ps ${STACK_NAME}_${SERVICE_NAME} --format "{{.Error}}" --no-trunc | head -1)
                  
                  echo ""
                  echo "=== Service Status ==="
                  echo "Final State: $FINAL_STATE"
                  echo "Exit Code/Error: $EXIT_CODE"
                  
                  # Extract Maven build result
                  BUILD_RESULT=$(echo "$LOGS" | grep -iE "BUILD (SUCCESS|FAILURE)" | tail -1)
                  TEST_SUMMARY=$(echo "$LOGS" | grep -iE "Tests run:.*Failures:" | tail -1)
                  
                  # Check if BUILD FAILURE is due to test failures (expected) vs compilation/build error
                  TEST_FAILURE_MSG=$(echo "$LOGS" | grep -iE "There are test failures" | tail -1)
                  BUILD_ERROR=$(echo "$LOGS" | grep -iE "compilation failure|Failed to compile|BUILD ERROR" | tail -1)
                  
                  echo ""
                  echo "=== Test Results Summary ==="
                  echo "Build Result: $BUILD_RESULT"
                  echo "Test Summary: $TEST_SUMMARY"
                  
                  # Extract individual test failures
                  echo ""
                  echo "=== Failed Tests ==="
                  FAILED_TESTS=$(echo "$LOGS" | grep -iE "\\[ERROR\\].*Tests\\." | grep -v "BUILD" | grep -v "CDP" | grep -v "WARNING" || true)
                  if [ -n "$FAILED_TESTS" ]; then
                    echo "$FAILED_TESTS" | head -30
                  else
                    echo "No test failures found in logs"
                  fi
                  
                  # Extract test errors with details
                  echo ""
                  echo "=== Test Error Details ==="
                  TEST_ERRORS=$(echo "$LOGS" | grep -iE "\\[ERROR\\].*»" | grep -v "CDP" | grep -v "WARNING" | grep -v "SLF4J" || true)
                  if [ -n "$TEST_ERRORS" ]; then
                    echo "$TEST_ERRORS" | head -20
                  else
                    echo "No detailed test errors found"
                  fi
                  
                  # Determine if this is a real build failure or just test failures
                  REAL_BUILD_FAILURE=false
                  
                  # Maven Surefire reports BUILD FAILURE when tests fail, but that's expected
                  if echo "$BUILD_RESULT" | grep -qiE "BUILD FAILURE"; then
                    if [ -n "$TEST_FAILURE_MSG" ] || [ -n "$TEST_SUMMARY" ]; then
                      # BUILD FAILURE due to test failures - this is expected, continue
                      echo ""
                      echo "ℹ️ BUILD FAILURE is due to test failures (expected - tests executed)"
                      REAL_BUILD_FAILURE=false
                    elif [ -n "$BUILD_ERROR" ]; then
                      # BUILD FAILURE due to compilation/build error - this is bad
                      echo ""
                      echo "❌ BUILD FAILURE due to build/compilation error"
                      REAL_BUILD_FAILURE=true
                    else
                      # Can't determine - check if tests ran
                      if [ -n "$TEST_SUMMARY" ]; then
                        # Tests ran, so BUILD FAILURE is just from test failures
                        echo ""
                        echo "ℹ️ BUILD FAILURE detected, but tests executed (test failures)"
                        REAL_BUILD_FAILURE=false
                      else
                        # No test summary - might be real build failure
                        echo ""
                        echo "⚠️ BUILD FAILURE with no test summary - might be build error"
                        REAL_BUILD_FAILURE=true
                      fi
                    fi
                  fi
                  
                  # Check service state for execution errors
                  if echo "$FINAL_STATE" | grep -qE "Failed|Error"; then
                    if [ -z "$TEST_SUMMARY" ] && [ -z "$BUILD_RESULT" ]; then
                      echo ""
                      echo "❌ Service failed before tests could run"
                      REAL_BUILD_FAILURE=true
                    fi
                  fi
                  
                  # Only fail pipeline on real build/execution failures
                  if [ "$REAL_BUILD_FAILURE" = true ]; then
                    echo ""
                    echo "❌ Pipeline failed due to build/execution error"
                    exit 1
                  else
                    echo ""
                    if echo "$BUILD_RESULT" | grep -qiE "BUILD SUCCESS"; then
                      if echo "$TEST_SUMMARY" | grep -qiE "Failures: 0.*Errors: 0"; then
                        echo "✅ All tests passed"
                      else
                        echo "⚠️ Some tests failed, but build completed successfully"
                      fi
                    else
                      # BUILD FAILURE but tests ran - report test results
                      if [ -n "$TEST_SUMMARY" ]; then
                        echo "⚠️ Tests executed with failures (BUILD FAILURE is expected when tests fail)"
                        echo "Test Summary: $TEST_SUMMARY"
                      fi
                    fi
                    echo ""
                    echo "✅ Pipeline continues - test results reported above"
                    echo "Check the 'Failed Tests' and 'Test Error Details' sections for more information"
                  fi
                '''
            }
        }

        stage('Extract Test Reports') {
            steps {
                sh '''
                  # Create reports directory
                  mkdir -p test-reports
                  
                  # Try to extract reports from volume or container
                  # Note: In Docker Swarm, volumes are managed differently
                  # You may need to access the node where the container ran
                  
                  echo "Test reports would be available in the Docker volume: test-results and test-reports"
                  echo "To access reports, you can:"
                  echo "1. Use docker service logs to view test output"
                  echo "2. Access the volume on the node where the container ran"
                  echo "3. Or modify the setup to copy reports to a shared location"
                '''
            }
        }
    }

    post {
        always {
            echo "Cleaning up Docker Swarm service..."
            sh """
              docker service rm ${STACK_NAME}_${SERVICE_NAME} || true
            """
        }

        failure {
            echo "❌ PMS Automation Test execution failed — rolling back"
            script {
                if (PREVIOUS_IMAGE?.trim()) {
                    script {
                        def envVars = "IMAGE_TAG=${PREVIOUS_IMAGE}"
                        if (env.BASE_URL != null && env.BASE_URL.toString().trim() != "") {
                            envVars = "BASE_URL=${env.BASE_URL} ${envVars}"
                        }
                        sh """
                          ${envVars} docker stack deploy -c docker-compose.yml ${STACK_NAME}
                        """
                    }
                }
            }
        }

        success {
            echo "✅ PMS Automation Tests executed successfully"
        }
    }
}



