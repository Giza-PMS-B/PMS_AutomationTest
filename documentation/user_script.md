# DevOps User Guide - PMS Automation Test

## Overview

This guide provides step-by-step instructions for using the DevOps scripts and Jenkins pipeline to run automated tests in Docker Swarm. This is a user-friendly guide focused on **how to use** the DevOps components.

---

## Table of Contents

1. [Quick Start](#quick-start)
2. [Jenkins Pipeline Usage](#jenkins-pipeline-usage)
3. [Manual Script Execution](#manual-script-execution)
4. [Docker Compose Deployment](#docker-compose-deployment)
5. [Viewing Test Results](#viewing-test-results)
6. [Troubleshooting](#troubleshooting)

---

## Quick Start

### Prerequisites

Before running the pipeline or scripts, ensure:

1. **Docker Swarm is initialized**
   ```bash
   docker swarm init
   ```

2. **Required network exists**
   ```bash
   docker network create --driver overlay pms-network
   ```

3. **Jenkins is configured** (for CI/CD)
   - Jenkins credentials are set up (`Docker-PAT`, `swarm-id`)
   - Jenkins has Docker access

### Running Tests via Jenkins

1. **Trigger the Pipeline**
   - Go to your Jenkins dashboard
   - Select the `PMS_AutomationTest` pipeline
   - Click "Build Now" or configure build parameters

2. **Monitor Execution**
   - Watch the pipeline stages in Jenkins console
   - Pipeline will automatically:
     - Build Docker image
     - Deploy to Swarm
     - Execute tests
     - Extract results
     - Clean up

3. **Access Results**
   - Test reports are extracted to `test-reports/` directory
   - Check Jenkins workspace for Allure reports

---

## Jenkins Pipeline Usage

### Pipeline Overview

The Jenkins pipeline (`Jenkinsfile`) automates the entire test execution process:

**Pipeline Stages:**
1. ✅ **Checkout** - Clones code from Git repository
2. ✅ **Verify Docker Swarm** - Ensures Swarm mode is active
3. ✅ **Docker Login** - Authenticates with Docker Hub
4. ✅ **Save Previous Image** - Captures current image for rollback
5. ✅ **Build Docker Image** - Builds and tags Docker image
6. ✅ **Deploy to Docker Swarm** - Deploys service to Swarm
7. ✅ **Verify Service is Running** - Confirms service started
8. ✅ **Wait for Test Execution** - Monitors test completion
9. ✅ **Check Test Results** - Analyzes test outcomes
10. ✅ **Extract Test Reports** - Copies reports to workspace

### Configuring Pipeline Parameters

#### Setting BASE_URL

You can override the application URL in two ways:

**Option 1: Jenkins Pipeline Configuration**
- Go to pipeline configuration
- Add environment variable: `BASE_URL=http://admin-frontend:80/`

**Option 2: Modify Jenkinsfile**
```groovy
environment {
    BASE_URL = "http://admin-frontend:80/"
}
```

#### Pipeline Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `IMAGE_NAME` | `wagihh/pms-automation-test` | Docker image name |
| `STACK_NAME` | `pms-automation` | Docker Swarm stack name |
| `SERVICE_NAME` | `pms-automation-test` | Service name |
| `BASE_URL` | (empty) | Application URL (uses properties file default) |

### Pipeline Post Actions

**On Success:**
- ✅ Tests executed successfully
- Reports extracted to workspace

**On Failure:**
- ❌ Automatic rollback to previous image (if available)
- Error logs displayed in console

---

## Manual Script Execution

### Running Scripts Locally

If you want to run tests manually without Jenkins:

#### Step 1: Build Docker Image
```bash
docker build -t wagihh/pms-automation-test:latest .
```

#### Step 2: Deploy to Swarm
```bash
export IMAGE_TAG=wagihh/pms-automation-test:latest
export BASE_URL=http://admin-frontend:80/
docker stack deploy -c docker-compose.yml pms-automation
```

#### Step 3: Wait for Tests
```bash
./wait-for-test-execution.sh pms-automation pms-automation-test
```

#### Step 4: Check Results
```bash
./check-test-results.sh pms-automation pms-automation-test
```

#### Step 5: Extract Reports
```bash
./extract-test-reports.sh pms-automation pms-automation-test
```

#### Step 6: Cleanup
```bash
docker stack rm pms-automation
```

### Script Descriptions

#### `wait-for-test-execution.sh`
**Purpose:** Monitors test execution until completion

**Usage:**
```bash
./wait-for-test-execution.sh [STACK_NAME] [SERVICE_NAME]
```

**Parameters:**
- `STACK_NAME` (optional): Default `pms-automation`
- `SERVICE_NAME` (optional): Default `pms-automation-test`

**What it does:**
- Checks service status every 5 seconds
- Waits up to 10 minutes for completion
- Captures container ID for later use
- Reports when tests finish

#### `check-test-results.sh`
**Purpose:** Analyzes test execution logs and reports results

**Usage:**
```bash
./check-test-results.sh [STACK_NAME] [SERVICE_NAME]
```

**What it does:**
- Retrieves full test execution logs
- Extracts Maven build results
- Identifies failed tests
- Distinguishes between test failures and build errors
- Exits with error code only on real build failures

**Output includes:**
- Full test execution logs
- Service status
- Test results summary
- Failed tests list
- Test error details

#### `extract-test-reports.sh`
**Purpose:** Copies test reports from container to local filesystem

**Usage:**
```bash
./extract-test-reports.sh [STACK_NAME] [SERVICE_NAME]
```

**What it does:**
- Finds the container that ran tests
- Extracts Allure results (`allure-results/`)
- Extracts Allure reports (`allure-report/`)
- Extracts Maven surefire reports (`surefire-reports/`)
- Falls back to Docker volumes if container not found

**Output location:**
- Reports saved to `./test-reports/` directory

### Network Setup Scripts

#### `setup-shared-network.sh`
**Purpose:** Creates a shared Docker network for all PMS services

**Usage:**
```bash
./setup-shared-network.sh [network-name]
```

**Example:**
```bash
./setup-shared-network.sh pms-network
```

#### `check-network.sh`
**Purpose:** Diagnostic tool to check network configuration

**Usage:**
```bash
./check-network.sh
```

**What it shows:**
- Network configuration for services
- DNS resolution status
- Network connectivity options

---

## Docker Compose Deployment

### Using docker-compose.yml (Swarm Mode)

**Deploy:**
```bash
export IMAGE_TAG=wagihh/pms-automation-test:latest
export BASE_URL=http://admin-frontend:80/
docker stack deploy -c docker-compose.yml pms-automation
```

**Monitor:**
```bash
docker service logs pms-automation_pms-automation-test --follow
docker service ps pms-automation_pms-automation-test
```

**Remove:**
```bash
docker stack rm pms-automation
```

### Using docker-compose.standalone.yml (Non-Swarm)

For local development without Swarm:

**Deploy:**
```bash
export IMAGE_TAG=wagihh/pms-automation-test:latest
export BASE_URL=http://localhost:8085/
docker-compose -f docker-compose.standalone.yml up
```

**Monitor:**
```bash
docker-compose -f docker-compose.standalone.yml logs -f
```

**Stop:**
```bash
docker-compose -f docker-compose.standalone.yml down
```

### Environment Variables

Configure test behavior via environment variables:

| Variable | Default | Description |
|----------|---------|-------------|
| `browser` | `chrome` | Browser to use (`chrome`, `firefox`, `edge`) |
| `headless` | `true` | Run browser in headless mode |
| `windowMaximize` | `true` | Maximize browser window |
| `baseUrl` | (from properties) | Application URL to test |
| `waitTimeOutSeconds` | `30` | Selenium timeout in seconds |

**Example:**
```bash
export BASE_URL=http://admin-frontend:80/
export browser=chrome
export headless=true
docker stack deploy -c docker-compose.yml pms-automation
```

---

## Viewing Test Results

### Allure Reports

After extracting reports, view Allure reports:

**Option 1: Using Allure Command Line**
```bash
cd test-reports
allure serve allure-results
```

**Option 2: Generate Static Report**
```bash
cd test-reports
allure generate allure-results -o allure-report
# Then open allure-report/index.html in browser
```

### Maven Surefire Reports

Surefire reports are in XML format:
```bash
cd test-reports/surefire-reports
# View XML files or use a report viewer
```

### Jenkins Integration

If running in Jenkins:
- Reports are automatically extracted to workspace
- Use Allure Jenkins plugin to display reports
- Reports persist across builds

---

## Troubleshooting

### Common Issues

#### 1. "Docker Swarm is not active"
**Solution:**
```bash
docker swarm init
```

#### 2. "network pms-network not found"
**Solution:**
```bash
docker network create --driver overlay pms-network
```

#### 3. Tests Can't Connect to Application
**Check:**
- Application service is running: `docker service ls | grep admin-frontend`
- Both services on same network: `docker network inspect pms-network`
- BASE_URL uses service name (not localhost): `http://admin-frontend:80/`

**Fix:**
```bash
# Verify network
docker network inspect pms-network

# Check service connectivity
docker service ps pms-automation_pms-automation-test
docker service ps pms-admin_admin-frontend
```

#### 4. Container Not Found When Extracting Reports
**Solution:**
- Reports may be in Docker volumes
- Script automatically falls back to volume extraction
- Check volumes: `docker volume ls | grep pms-automation`

#### 5. Tests Timeout
**Check logs:**
```bash
docker service logs pms-automation_pms-automation-test --tail 500
```

**Possible causes:**
- Application not responding
- Network connectivity issues
- Tests stuck in infinite loop

### Debug Commands

**View service status:**
```bash
docker service ps pms-automation_pms-automation-test
```

**View logs:**
```bash
docker service logs pms-automation_pms-automation-test --follow
docker service logs pms-automation_pms-automation-test --tail 1000
```

**Check network:**
```bash
docker network inspect pms-network
docker network ls
```

**List volumes:**
```bash
docker volume ls | grep pms-automation
```

**Inspect service:**
```bash
docker service inspect pms-automation_pms-automation-test
```

### Getting Help

If issues persist:
1. Check Jenkins console output for detailed error messages
2. Review Docker service logs
3. Verify all prerequisites are met
4. Check network connectivity between services
5. Review test execution logs in `check-test-results.sh` output

---

## Best Practices

### 1. Always Clean Up
After test execution, remove the stack:
```bash
docker stack rm pms-automation
```

### 2. Monitor Resource Usage
Check resource consumption:
```bash
docker stats
```

### 3. Use Appropriate BASE_URL
- **Same Swarm:** Use service name (`http://admin-frontend:80/`)
- **Host machine:** Use `http://host.docker.internal:8085/`
- **External:** Use full URL (`http://your-domain.com:8085/`)

### 4. Review Logs Regularly
Monitor logs during execution to catch issues early:
```bash
docker service logs pms-automation_pms-automation-test --follow
```

### 5. Version Your Images
Use build numbers or tags for image versions:
```bash
docker build -t wagihh/pms-automation-test:1.0.0 .
```

---

## Quick Reference

### Essential Commands

```bash
# Initialize Swarm
docker swarm init

# Create network
docker network create --driver overlay pms-network

# Build image
docker build -t wagihh/pms-automation-test:latest .

# Deploy
export IMAGE_TAG=wagihh/pms-automation-test:latest
docker stack deploy -c docker-compose.yml pms-automation

# Monitor
docker service logs pms-automation_pms-automation-test --follow

# Extract reports
./extract-test-reports.sh pms-automation pms-automation-test

# Cleanup
docker stack rm pms-automation
```

### Key Files

- `Jenkinsfile` - CI/CD pipeline definition
- `docker-compose.yml` - Swarm deployment configuration
- `docker-compose.standalone.yml` - Standalone deployment
- `Dockerfile` - Docker image build definition
- `wait-for-test-execution.sh` - Test execution monitor
- `check-test-results.sh` - Results analyzer
- `extract-test-reports.sh` - Report extractor

---

## Support

For technical details and architecture information, see `DEVOPS_TECHNICAL.md`.

