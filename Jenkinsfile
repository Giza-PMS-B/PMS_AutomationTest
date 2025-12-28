pipeline {
    agent any

    environment {
        IMAGE_NAME     = "wagihh/pms-automation-test"
        STACK_NAME     = "pms-automation"
        SERVICE_NAME   = "pms-automation-test"
        USE_SWARM       = "${USE_SWARM:-false}"  // Set to "false" to use standalone docker-compose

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
            when {
                expression { env.USE_SWARM == "true" }
            }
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
            when {
                expression { env.USE_SWARM == "true" }
            }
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

        stage('Deploy to Docker Swarm') {
            when {
                expression { env.USE_SWARM == "true" }
            }
            steps {
                script {
                    def envVars = "IMAGE_TAG=${BUILD_IMAGE}"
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

        stage('Deploy Standalone Container') {
            when {
                expression { env.USE_SWARM == "false" }
            }
            steps {
                script {
                    // Stop and remove existing container if it exists
                    sh """
                      docker-compose -f docker-compose.standalone.yml down || true
                    """
                    // Build environment variables
                    def envVars = "IMAGE_TAG=${BUILD_IMAGE}"
                    if (env.BASE_URL != null && env.BASE_URL.toString().trim() != "") {
                        envVars = "BASE_URL=${env.BASE_URL} ${envVars}"
                        echo "Using BASE_URL: ${env.BASE_URL}"
                    } else {
                        echo "BASE_URL not set, will use properties file default"
                    }
                    sh """
                      ${envVars} docker-compose -f docker-compose.standalone.yml up -d
                    """
                }
            }
        }

        stage('Verify Service is Running') {
            when {
                expression { env.USE_SWARM == "true" }
            }
            steps {
                sh """
                  SERVICE="${STACK_NAME}_${SERVICE_NAME}"
                  i=0
                  while [ \$i -lt 60 ]; do
                    i=\$((i + 1))
                    RUNNING_TASKS=\$(docker service ps \${SERVICE} --format "{{.CurrentState}}" 2>/dev/null | grep -cE "^Running" || echo "0")
                    if [ "\${RUNNING_TASKS}" -ge "1" ]; then
                      echo "✅ Service \${SERVICE} is running"
                      exit 0
                    fi
                    STATE=\$(docker service ps \${SERVICE} --format "{{.CurrentState}}" 2>/dev/null | head -n1 || echo "not found")
                    echo "Waiting for service... (\$i/60) - Current state: \${STATE}"
                    sleep 2
                  done
                  echo "❌ Service \${SERVICE} failed to start"
                  docker service ps \${SERVICE} --no-trunc
                  exit 1
                """
            }
        }

        stage('Verify Container is Running') {
            when {
                expression { env.USE_SWARM == "false" }
            }
            steps {
                sh """
                  CONTAINER="${SERVICE_NAME}"
                  i=0
                  while [ \$i -lt 30 ]; do
                    i=\$((i + 1))
                    if docker ps --format "{{.Names}}" | grep -q "^\${CONTAINER}\$"; then
                      echo "✅ Container \${CONTAINER} is running"
                      exit 0
                    fi
                    echo "Waiting for container... (\$i/30)"
                    sleep 2
                  done
                  echo "❌ Container \${CONTAINER} failed to start"
                  docker ps -a --filter "name=\${CONTAINER}"
                  exit 1
                """
            }
        }

        stage('Wait for Test Execution') {
            steps {
                script {
                    if (env.USE_SWARM == "true") {
                        sh "./wait-for-test-execution.sh ${STACK_NAME} ${SERVICE_NAME}"
                    } else {
                        sh "./wait-for-test-execution-standalone.sh ${SERVICE_NAME}"
                    }
                }
            }
        }

        stage('Check Test Results') {
            when {
                expression { env.USE_SWARM == "true" }
            }
            steps {
                sh "./check-test-results.sh ${STACK_NAME} ${SERVICE_NAME}"
            }
        }

        stage('Extract Test Reports') {
            steps {
                script {
                    if (env.USE_SWARM == "true") {
                        sh "./extract-test-reports.sh ${STACK_NAME} ${SERVICE_NAME}"
                    } else {
                        sh "./extract-test-reports-standalone.sh ${SERVICE_NAME}"
                    }
                }
            }
        }
    }

    post {
        always {
            echo "Pipeline Completed!!"
        }

        failure {
            echo "❌ PMS Automation Test execution failed"
            script {
                if (env.USE_SWARM == "true" && PREVIOUS_IMAGE?.trim()) {
                    echo "Rolling back to previous image..."
                    def envVars = "IMAGE_TAG=${PREVIOUS_IMAGE}"
                    if (env.BASE_URL != null && env.BASE_URL.toString().trim() != "") {
                        envVars = "BASE_URL=${env.BASE_URL} ${envVars}"
                    }
                    sh """
                      ${envVars} docker stack deploy -c docker-compose.yml ${STACK_NAME}
                    """
                } else if (env.USE_SWARM == "false") {
                    echo "Cleaning up standalone container..."
                    sh """
                      docker-compose -f docker-compose.standalone.yml down || true
                    """
                }
            }
        }

        success {
            echo "✅ PMS Automation Tests executed successfully"
        }
    }
}



