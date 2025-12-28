pipeline {
    agent any

    parameters {
        booleanParam(
            name: 'VISIBLE_CHROME',
            defaultValue: false,
            description: 'Enable visible Chrome (requires VNC server). Default: false (headless)'
        )
        string(
            name: 'VNC_DISPLAY',
            defaultValue: ':1',
            description: 'VNC display number (e.g., :1, :2). Only used if VISIBLE_CHROME is true'
        )
    }

    environment {
        IMAGE_NAME     = "wagihh/pms-automation-test"
        STACK_NAME     = "pms-automation"
        SERVICE_NAME   = "pms-automation-test"

        BUILD_IMAGE    = "${IMAGE_NAME}:${BUILD_NUMBER}"
        LATEST_IMAGE   = "${IMAGE_NAME}:latest"
        PREVIOUS_IMAGE = ""
        BASE_URL       = ""
        
        // Chrome visibility settings
        HEADLESS       = "${params.VISIBLE_CHROME ? 'false' : 'true'}"
        DISPLAY        = "${params.VISIBLE_CHROME ? params.VNC_DISPLAY : ''}"
    }

    stages {

        stage('Debug Parameters') {
            steps {
                script {
                    echo "═══════════════════════════════════════════════════════════════"
                    echo "🔍 PARAMETER DEBUG INFO"
                    echo "═══════════════════════════════════════════════════════════════"
                    echo "VISIBLE_CHROME parameter: ${params.VISIBLE_CHROME}"
                    echo "VISIBLE_CHROME type: ${params.VISIBLE_CHROME.getClass().getName()}"
                    echo "VISIBLE_CHROME == true: ${params.VISIBLE_CHROME == true}"
                    echo "VISIBLE_CHROME == 'true': ${params.VISIBLE_CHROME == 'true'}"
                    echo "VNC_DISPLAY parameter: ${params.VNC_DISPLAY}"
                    echo "═══════════════════════════════════════════════════════════════"
                }
            }
        }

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

        stage('Setup VNC Server (if visible Chrome enabled)') {
            when {
                expression { 
                    return params.VISIBLE_CHROME == true || 
                           params.VISIBLE_CHROME == 'true' ||
                           (params.VISIBLE_CHROME != null && params.VISIBLE_CHROME.toString().toLowerCase() == 'true')
                }
            }
            steps {
                script {
                    echo "🌐 Setting up VNC server for visible Chrome..."
                    echo "VISIBLE_CHROME parameter value: ${params.VISIBLE_CHROME}"
                    echo "VNC_DISPLAY parameter value: ${params.VNC_DISPLAY}"
                    
                    def vncDisplay = params.VNC_DISPLAY ?: ':1'
                    def displayNum = vncDisplay.replace(':', '')
                    
                    sh """
                        set -e
                        echo "═══════════════════════════════════════════════════════════════"
                        echo "🔧 VNC SERVER SETUP"
                        echo "═══════════════════════════════════════════════════════════════"
                        
                        # Check if VNC server is installed
                        if ! command -v vncserver &> /dev/null; then
                          echo "📦 Installing VNC server..."
                          sudo apt-get update -qq
                          sudo apt-get install -y tigervnc-standalone-server tigervnc-common
                          echo "✅ VNC server installed"
                        else
                          echo "✅ VNC server already installed"
                        fi
                        
                        # Check if VNC server is already running on the specified display
                        DISPLAY_NUM='${displayNum}'
                        VNC_DISPLAY='${vncDisplay}'
                        
                        if pgrep -f "vncserver.*:\${DISPLAY_NUM}" > /dev/null; then
                          echo "✅ VNC server already running on \${VNC_DISPLAY}"
                        else
                          echo "🚀 Starting VNC server on \${VNC_DISPLAY}..."
                          # Kill any existing VNC on this display first
                          vncserver -kill \${VNC_DISPLAY} 2>/dev/null || true
                          # Start VNC server
                          vncserver \${VNC_DISPLAY} -geometry 1920x1080 -depth 24 -localhost no
                          echo "✅ VNC server started successfully"
                        fi
                        
                        # Verify VNC is running
                        sleep 2
                        if pgrep -f "vncserver.*:\${DISPLAY_NUM}" > /dev/null; then
                          VNC_PORT=\$((5900 + \${DISPLAY_NUM}))
                          VM_IP=\$(hostname -I | awk '{print \$1}')
                          echo ""
                          echo "═══════════════════════════════════════════════════════════════"
                          echo "✅ VNC SERVER READY"
                          echo "═══════════════════════════════════════════════════════════════"
                          echo "Display: \${VNC_DISPLAY}"
                          echo "Port: \${VNC_PORT}"
                          echo "Connect to: \${VM_IP}:\${VNC_PORT}"
                          echo ""
                          echo "To view Chrome:"
                          echo "  1. Install VNC Viewer"
                          echo "  2. Connect to: \${VM_IP}:\${VNC_PORT}"
                          echo "═══════════════════════════════════════════════════════════════"
                        else
                          echo "❌ ERROR: VNC server failed to start"
                          exit 1
                        fi
                    """
                }
            }
        }

        stage('Deploy to Docker Swarm') {
            steps {
                script {
                    echo "🚀 Deploying to Docker Swarm..."
                    if (params.VISIBLE_CHROME) {
                        def displayNum = Integer.parseInt(params.VNC_DISPLAY.replace(':', ''))
                        def vncPort = 5900 + displayNum
                        echo "  • Chrome Mode: VISIBLE (headless=false)"
                        echo "  • Display: ${params.VNC_DISPLAY}"
                        echo "  • VNC Port: ${vncPort}"
                    } else {
                        echo "  • Chrome Mode: HEADLESS (default)"
                    }
                    
                    // Build environment variables for docker stack deploy
                    def envVars = "IMAGE_TAG=${BUILD_IMAGE}"
                    
                    // Add HEADLESS environment variable
                    envVars = "HEADLESS=${env.HEADLESS} ${envVars}"
                    
                    // Add DISPLAY if visible Chrome is enabled
                    if (params.VISIBLE_CHROME && env.DISPLAY) {
                        envVars = "DISPLAY=${env.DISPLAY} ${envVars}"
                    }
                    
                    // Add placement constraint for visible Chrome (run on manager node where VNC is set up)
                    if (params.VISIBLE_CHROME) {
                        envVars = "PLACEMENT_CONSTRAINT=node.role==manager ${envVars}"
                    }
                    
                    // Only add BASE_URL if it's set and not empty
                    if (env.BASE_URL != null && env.BASE_URL.toString().trim() != "") {
                        envVars = "BASE_URL=${env.BASE_URL} ${envVars}"
                        echo "Using BASE_URL: ${env.BASE_URL}"
                    } else {
                        echo "BASE_URL not set, will use properties file default"
                    }
                    
                    echo ""
                    echo "Deploying with environment variables:"
                    echo "${envVars}"
                    echo ""
                    
                    sh """
                      ${envVars} docker stack deploy -c docker-compose.yml ${STACK_NAME}
                    """
                }
            }
        }

        stage('Verify Service is Running') {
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

        stage('Wait for Test Execution') {
            steps {
                sh "./wait-for-test-execution.sh ${STACK_NAME} ${SERVICE_NAME}"
            }
        }

        stage('Check Test Results') {
            steps {
                sh "./check-test-results.sh ${STACK_NAME} ${SERVICE_NAME}"
            }
        }

        stage('Extract Test Reports') {
            steps {
                script {
                    // Small delay to ensure container state is finalized
                    sh "sleep 2"
                    sh "./extract-test-reports.sh ${STACK_NAME} ${SERVICE_NAME}"
                }
            }
        }
        
        stage('Display VNC Connection Info (if visible Chrome enabled)') {
            when {
                expression { 
                    return params.VISIBLE_CHROME == true || 
                           params.VISIBLE_CHROME == 'true' ||
                           (params.VISIBLE_CHROME != null && params.VISIBLE_CHROME.toString().toLowerCase() == 'true')
                }
            }
            steps {
                script {
                    def displayNum = params.VNC_DISPLAY.replace(':', '')
                    def vncPort = 5900 + Integer.parseInt(displayNum)
                    sh """
                        echo ""
                        echo "═══════════════════════════════════════════════════════════════"
                        echo "🖥️  VNC CONNECTION INFORMATION"
                        echo "═══════════════════════════════════════════════════════════════"
                        echo ""
                        echo "To view Chrome running in the container:"
                        echo "  1. Install VNC Viewer on your local machine"
                        echo "  2. Connect to: \$(hostname -I | awk '{print \$1}'):${vncPort}"
                        echo "     Or use SSH port forwarding:"
                        echo "     ssh -L ${vncPort}:localhost:${vncPort} user@\$(hostname -I | awk '{print \$1}')"
                        echo "     Then connect VNC viewer to: localhost:${vncPort}"
                        echo ""
                        echo "VNC Display: ${params.VNC_DISPLAY}"
                        echo "VNC Port: ${vncPort}"
                        echo ""
                        echo "═══════════════════════════════════════════════════════════════"
                    """
                }
            }
        }
    }

    post {
        always {
            echo "Pipeline Completed!!"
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



