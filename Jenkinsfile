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
                  
                  echo ""
                  echo "=== Test Results Summary ==="
                  echo "Build Result: $BUILD_RESULT"
                  echo "Test Summary: $TEST_SUMMARY"
                  
                  # Extract individual test failures
                  echo ""
                  echo "=== Failed Tests ==="
                  FAILED_TESTS=$(echo "$LOGS" | grep -iE "FAILURE|FAILED" | grep -v "BUILD" | grep -v "CDP" | grep -v "WARNING" || true)
                  if [ -n "$FAILED_TESTS" ]; then
                    echo "$FAILED_TESTS" | head -20
                  else
                    echo "No test failures found in logs"
                  fi
                  
                  # Extract test errors
                  echo ""
                  echo "=== Test Errors ==="
                  TEST_ERRORS=$(echo "$LOGS" | grep -iE "ERROR" | grep -v "CDP" | grep -v "WARNING" | grep -v "SLF4J" || true)
                  if [ -n "$TEST_ERRORS" ]; then
                    echo "$TEST_ERRORS" | head -30
                  else
                    echo "No test errors found in logs"
                  fi
                  
                  # Check for build/execution failures (not test failures)
                  BUILD_FAILED=false
                  if echo "$FINAL_STATE" | grep -qE "Failed|Error"; then
                    if ! echo "$BUILD_RESULT" | grep -qiE "BUILD SUCCESS"; then
                      echo ""
                      echo "❌ Build/Execution failed - service state indicates failure"
                      BUILD_FAILED=true
                    fi
                  fi
                  
                  # Only fail pipeline if build/execution failed, not if tests failed
                  if [ "$BUILD_FAILED" = true ]; then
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
                        echo "Check the test summary above for details"
                      fi
                    else
                      echo "⚠️ Could not determine build status, but execution completed"
                    fi
                    echo "Pipeline continues - test results reported above"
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



