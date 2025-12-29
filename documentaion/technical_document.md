# Technical Documentation - DevOps

This document provides technical details about the DevOps infrastructure, architecture, and implementation for the PMS Automation Test project.

## Table of Contents
1. [Architecture Overview](#architecture-overview)
2. [Jenkins Pipeline](#jenkins-pipeline)
3. [Docker Configuration](#docker-configuration)
4. [Scripts Technical Details](#scripts-technical-details)
5. [Volume Management](#volume-management)
6. [Container Lifecycle](#container-lifecycle)
7. [Error Handling](#error-handling)

---

## Architecture Overview

### Components

```
Jenkins Pipeline
    ↓
Docker Swarm Stack
    ↓
Test Container (runs tests)
    ↓
Docker Volumes (persist results)
```

### Flow

1. **Jenkins** checks out code from Git (`trial` branch)
2. **Builds** Docker image with Maven and test dependencies
3. **Deploys** to Docker Swarm as a service
4. **Container** runs tests (EN then AR)
5. **Results** saved to volumes and container filesystem
6. **Scripts** extract results and check status
7. **Container** exits when tests complete

---

## Jenkins Pipeline

### File: `Jenkinsfile`

**Pipeline Stages**:

1. **Checkout**: Git checkout from `trial` branch
2. **Verify Docker Swarm**: Ensures Swarm is active
3. **Docker Login**: Authenticates with Docker Hub
4. **Save Previous Image**: Captures current image for rollback
5. **Build Docker Image**: Builds with `--no-cache` flag
6. **Deploy to Docker Swarm**: Deploys stack with new image
7. **Verify Service Running**: Waits for service to start
8. **Wait for Test Execution**: Waits for tests to complete
9. **Check Test Results**: Analyzes test output
10. **Extract Test Reports**: Copies reports from container

**Post Actions**:
- **Always**: Prints completion message
- **Failure**: Rolls back to previous image if available
- **Success**: Confirms successful execution

**Key Features**:
- Uses `--no-cache` for clean builds
- Saves previous image for rollback capability
- Handles BASE_URL environment variable
- Exits with container's exit code (0 = success, 1 = failure)

---

## Docker Configuration

### Dockerfile

**Multi-stage Build**:

**Stage 1: Builder**
- Base: `maven:3.9-eclipse-temurin-21`
- Purpose: Compile Java code
- Steps:
  1. Copy `pom.xml` (for dependency caching)
  2. Download dependencies
  3. Copy source code
  4. Compile (`mvn clean compile`)

**Stage 2: Runtime**
- Base: `eclipse-temurin:21-jdk-jammy`
- Purpose: Run tests
- Installs:
  - Chrome and ChromeDriver (via Chrome for Testing API)
  - Maven
  - System dependencies for headless browser

**CMD Execution**:
1. Runs EN tests → saves to `/app/reports/en-results/`
2. Runs AR tests → saves to `/app/reports/ar-results/`
3. Merges results → `/app/reports/allure-results/`
4. Generates combined Allure report
5. Exits with combined exit code

**Key Points**:
- Uses Chrome for Testing (not apt repository)
- Handles architecture detection (amd64/arm64)
- Falls back to hardcoded Chrome version if API fails
- Copies results to volumes before exit

### docker-compose.yml

**Service Configuration**:

```yaml
pms-automation-test:
  image: ${IMAGE_TAG}  # Set by Jenkins
  restart_policy: none  # Container exits after tests
  replicas: 1
  resources:
    limits:
      cpus: '0.5'
      memory: 1G
  volumes:
    - test-results:/app/reports/allure-results
    - test-reports:/app/reports/allure-report
```

**Volumes**:
- `test-results`: Stores Allure test results
- `test-reports`: Stores Allure HTML reports

**Network**: Uses external `pms-network`

**Environment Variables**:
- Passed from docker-compose.yml to container
- Used by Dockerfile CMD to configure Maven

---

## Scripts Technical Details

### `wait-for-test-execution.sh`

**Algorithm**:
1. Captures container ID early (while running)
2. Polls every 5 seconds:
   - Checks if container is running (`docker ps`)
   - If not running, checks if exited (`docker ps -a`)
   - Falls back to service task state
3. When container exits:
   - Saves container ID to file
   - Breaks loop
4. Gets container exit code
5. Exits with code 0 (allows pipeline to continue)

**Timeout**: 1800 seconds (30 minutes)

**Container Detection**:
- Primary: `docker ps --filter "name=..."` (running)
- Secondary: `docker ps -a --filter "name=..."` (stopped)
- Fallback: Service task state

**Exit Code Handling**:
- Validates exit code is numeric
- Handles "unknown" values gracefully
- Falls back to service status if needed
- Always exits 0 to proceed pipeline

### `check-test-results.sh`

**Log Retrieval Methods** (in order):
1. Container logs (from saved container ID)
2. Service logs (if service exists)
3. Find container and get logs

**Analysis**:
- Extracts Maven BUILD SUCCESS/FAILURE
- Parses test summary (Tests run, Failures, Errors)
- Distinguishes test failures vs build errors
- Shows failed test names
- Shows error details

**Timeout Protection**: Uses `timeout` command for all Docker operations

### `extract-test-reports.sh`

**Container Finding Methods** (in order):
1. Saved container ID file (from wait script)
2. Most recent service task container
3. Most recent stopped container (sorted by CreatedAt)
4. Any container with service name (sorted by CreatedAt)

**Report Locations** (tried in order):
1. `/app/reports/allure-results` (merged)
2. `/app/target/allure-results` (fallback)
3. `/app/reports/allure-report` (HTML)
4. `/app/target/allure-report` (fallback)
5. `/app/reports/en-results` (EN only)
6. `/app/reports/ar-results` (AR only)
7. `/app/target/surefire-reports` (Maven)

**Volume Fallback**:
- If container not found, tries Docker volumes
- Creates temporary container to access volumes
- Copies from volumes to local filesystem

### `manual-extract-results.sh`

**Similar to extract-test-reports.sh but**:
- More verbose output
- Shows container details (creation time, status, exit code)
- Verifies what was extracted
- Provides viewing instructions

---

## Volume Management

### Volume Names

- `${STACK_NAME}_test-results` → `/app/reports/allure-results`
- `${STACK_NAME}_test-reports` → `/app/reports/allure-report`

### Volume Lifecycle

1. **Created**: When stack is deployed first time
2. **Mounted**: To container during test execution
3. **Populated**: By container writing test results
4. **Persisted**: After container exits
5. **Accessed**: By extract scripts or manual extraction

### Volume Cleanup

**Manual Cleanup**:
```bash
# Remove specific volume
docker volume rm pms-automation_test-results

# Remove all unused volumes (careful!)
docker volume prune
```

**Automatic**: Volumes persist until manually removed

---

## Container Lifecycle

### States

1. **Created**: Service task created by Swarm
2. **Running**: Container executing tests
3. **Exited**: Tests completed, container stopped
4. **Removed**: (Only if manually removed or Swarm cleanup)

### Exit Codes

- **0**: All tests passed (EN and AR)
- **1**: Tests failed or error occurred

### Detection Logic

**Running Detection**:
```bash
docker ps --filter "name=${SERVICE_FULL_NAME}"
```

**Exited Detection**:
```bash
docker ps -a --filter "name=${SERVICE_FULL_NAME}" --filter "status=exited"
```

**Service Task State**:
```bash
docker service ps ${SERVICE_FULL_NAME} --format "{{.CurrentState}}"
```

---

## Error Handling

### Build Failures

**Compilation Errors**:
- Detected in Dockerfile builder stage
- Build fails before runtime stage
- No container created

**Solution**: Fix Java code, rebuild

### Container Startup Failures

**Detection**: Service never reaches "Running" state

**Check**:
```bash
docker service ps pms-automation_pms-automation-test --no-trunc
```

**Common Causes**:
- Image not found
- Network not available
- Resource constraints

### Test Execution Failures

**Detection**: Container exits with code 1

**Check Logs**:
```bash
docker logs <CONTAINER_ID>
```

**Types**:
- Test failures (expected - tests ran)
- Build errors (critical - compilation failed)
- Runtime errors (critical - application crashed)

### Timeout Handling

**Wait Script Timeout**:
- Max wait: 1800 seconds (30 minutes)
- Checks every 5 seconds
- Shows progress every 30 seconds

**On Timeout**:
- Checks if container actually exited
- Saves container ID if found
- Exits with appropriate code

### Container Not Found

**Causes**:
- Container removed
- Wrong service name
- Swarm cleanup

**Solutions**:
1. Check service: `docker service ls`
2. Check volumes: `docker volume ls`
3. Use manual extraction script

---

## Performance Considerations

### Resource Limits

- **CPU**: 0.5 cores (configurable in docker-compose.yml)
- **Memory**: 1GB (configurable in docker-compose.yml)

### Optimization

- Multi-stage build reduces final image size
- Dependency caching in builder stage
- Volume mounts avoid copying large files
- `--no-cache` ensures clean builds

### Expected Durations

- **Build**: ~5-10 minutes (with dependencies)
- **EN Tests**: ~3-5 minutes
- **AR Tests**: ~3-5 minutes
- **Report Generation**: ~1 minute
- **Total**: ~10-20 minutes (depending on test count)

---

## Security Considerations

### Credentials

- Docker Hub credentials stored in Jenkins credentials store
- Git credentials stored in Jenkins credentials store
- Never hardcoded in files

### Network

- Uses external network (`pms-network`)
- Network must exist before deployment
- Container isolated from host network

### Resource Limits

- CPU and memory limits prevent resource exhaustion
- `restart_policy: none` prevents runaway containers

---

## Maintenance

### Updating Chrome Version

**Location**: Dockerfile line 85

**Current**: Fallback version `131.0.6778.85`

**Update**:
1. Change fallback version
2. Or let API fetch latest (automatic)

### Adjusting Timeouts

**Wait Script**: `wait-for-test-execution.sh` line 10
```bash
MAX_WAIT=1800  # 30 minutes
```

**Expected Time**: `wait-for-test-execution.sh` line 11
```bash
EXPECTED_TIME=600  # 10 minutes
```

### Changing Resource Limits

**Location**: `docker-compose.yml` lines 20-22

```yaml
resources:
  limits:
    cpus: '0.5'
    memory: 1G
```

---

## Debugging

### Enable Debug Logging

**Docker Build**:
```bash
docker build --progress=plain --no-cache -t test .
```

**Docker Service**:
```bash
docker service logs pms-automation_pms-automation-test --follow
```

**Container**:
```bash
docker logs <CONTAINER_ID> --follow
```

### Common Issues

1. **Swarm not active**: Run `docker swarm init`
2. **Network missing**: Create `pms-network` first
3. **Volume permissions**: Check volume mount paths
4. **Chrome download fails**: Check internet connectivity
5. **Tests hang**: Check resource limits and logs

---

## File Structure

```
.
├── Jenkinsfile                 # Jenkins pipeline definition
├── Dockerfile                  # Multi-stage Docker build
├── docker-compose.yml          # Docker Swarm service definition
├── .dockerignore              # Files to exclude from build
├── wait-for-test-execution.sh # Wait for tests to complete
├── check-test-results.sh      # Check and display test results
├── extract-test-reports.sh    # Extract reports from container
└── manual-extract-results.sh  # Manual extraction script
```

---

## Version Information

- **Maven**: 3.9
- **Java**: 21 (Eclipse Temurin)
- **Chrome**: Latest stable (via Chrome for Testing API)
- **Docker Compose**: 3.9
- **Docker Swarm**: (version from Docker installation)

---

## References

- [Docker Swarm Documentation](https://docs.docker.com/engine/swarm/)
- [Jenkins Pipeline Documentation](https://www.jenkins.io/doc/book/pipeline/)
- [Chrome for Testing](https://googlechromelabs.github.io/chrome-for-testing/)
- [Allure Framework](https://docs.qameta.io/allure/)


