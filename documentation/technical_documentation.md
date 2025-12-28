# DevOps Technical Documentation - PMS Automation Test

## Overview

This document provides technical details about the DevOps infrastructure, architecture, and implementation of the PMS Automation Test project. This is a technical deep-dive for developers and DevOps engineers.

---

## Table of Contents

1. [Architecture](#architecture)
2. [Jenkins Pipeline Implementation](#jenkins-pipeline-implementation)
3. [Docker Configuration](#docker-configuration)
4. [Script Implementation Details](#script-implementation-details)
5. [Network Architecture](#network-architecture)
6. [Image Build Process](#image-build-process)
7. [Service Lifecycle](#service-lifecycle)
8. [Error Handling & Recovery](#error-handling--recovery)
9. [Performance Considerations](#performance-considerations)

---

## Architecture

### System Architecture

```
┌─────────────────┐
│   Jenkins CI    │
│   (Orchestrator)│
└────────┬────────┘
         │
         ├─── Build Stage ───┐
         │                    │
         ├─── Deploy Stage ──┤
         │                    │
         └─── Monitor Stage ─┤
                              │
                    ┌─────────▼─────────┐
                    │  Docker Swarm     │
                    │                   │
                    │  ┌─────────────┐  │
                    │  │ Test Service│  │
                    │  │ (Container) │  │
                    │  └──────┬──────┘  │
                    │         │         │
                    │  ┌──────▼──────┐  │
                    │  │   Network   │  │
                    │  │  (Overlay)  │  │
                    │  └──────┬──────┘  │
                    │         │         │
                    │  ┌──────▼──────┐  │
                    │  │ Application │  │
                    │  │   Service   │  │
                    │  └─────────────┘  │
                    └───────────────────┘
```

### Component Interaction Flow

```
1. Jenkins triggers pipeline
   ↓
2. Checkout code from Git
   ↓
3. Verify Docker Swarm status
   ↓
4. Authenticate with Docker Hub
   ↓
5. Build Docker image (multi-stage)
   ↓
6. Deploy service to Swarm
   ↓
7. Service starts → Executes tests
   ↓
8. Monitor service completion
   ↓
9. Extract logs and analyze results
   ↓
10. Copy reports from container/volumes
   ↓
11. Cleanup service
```

---

## Jenkins Pipeline Implementation

### Pipeline Structure

The `Jenkinsfile` implements a declarative pipeline with the following structure:

```groovy
pipeline {
    agent any
    environment { /* variables */ }
    stages { /* execution stages */ }
    post { /* cleanup actions */ }
}
```

### Environment Variables

| Variable | Purpose | Default |
|----------|---------|---------|
| `IMAGE_NAME` | Docker image repository name | `wagihh/pms-automation-test` |
| `STACK_NAME` | Docker Swarm stack identifier | `pms-automation` |
| `SERVICE_NAME` | Service name within stack | `pms-automation-test` |
| `BUILD_IMAGE` | Tagged image with build number | `${IMAGE_NAME}:${BUILD_NUMBER}` |
| `LATEST_IMAGE` | Latest tag for convenience | `${IMAGE_NAME}:latest` |
| `PREVIOUS_IMAGE` | Previous image for rollback | (captured at runtime) |
| `BASE_URL` | Application URL override | (empty, uses properties) |

### Stage-by-Stage Breakdown

#### Stage 1: Checkout
```groovy
git(
    url: 'https://github.com/Giza-PMS-B/PMS_AutomationTest.git',
    branch: 'devops2',
    credentialsId: 'swarm-id'
)
```
- Clones repository using Jenkins credentials
- Checks out specified branch

#### Stage 2: Verify Docker Swarm
```bash
STATE=$(docker info --format '{{.Swarm.LocalNodeState}}')
if [ "$STATE" != "active" ]; then exit 1; fi
```
- Validates Swarm mode is active
- Fails fast if Swarm not initialized

#### Stage 3: Docker Login
```groovy
withCredentials([usernamePassword(
    credentialsId: 'Docker-PAT',
    usernameVariable: 'DOCKER_USER',
    passwordVariable: 'DOCKER_PASS'
)]) {
    sh 'echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin'
}
```
- Uses Jenkins credentials store
- Authenticates for image push/pull

#### Stage 4: Save Previous Image
```groovy
PREVIOUS_IMAGE = sh(
    script: "docker service inspect ${STACK_NAME}_${SERVICE_NAME} --format '{{.Spec.TaskTemplate.ContainerSpec.Image}}' 2>/dev/null || echo ''",
    returnStdout: true
).trim()
```
- Captures current service image
- Used for rollback on failure
- Handles case where service doesn't exist

#### Stage 5: Build Docker Image
```bash
docker build -t ${BUILD_IMAGE} .
docker tag ${BUILD_IMAGE} ${LATEST_IMAGE}
```
- Builds image with build number tag
- Tags as `latest` for convenience
- Leverages Docker layer caching

#### Stage 6: Deploy to Docker Swarm
```groovy
def envVars = "IMAGE_TAG=${BUILD_IMAGE}"
if (env.BASE_URL != null && env.BASE_URL.toString().trim() != "") {
    envVars = "BASE_URL=${env.BASE_URL} ${envVars}"
}
sh "${envVars} docker stack deploy -c docker-compose.yml ${STACK_NAME}"
```
- Conditionally includes BASE_URL
- Uses `docker stack deploy` for Swarm
- Updates existing stack or creates new

#### Stage 7: Verify Service is Running
```bash
while [ $i -lt 60 ]; do
    RUNNING_TASKS=$(docker service ps ${SERVICE} --format "{{.CurrentState}}" | grep -cE "^Running")
    if [ "${RUNNING_TASKS}" -ge "1" ]; then exit 0; fi
    sleep 2
done
```
- Polls service status every 2 seconds
- Maximum 60 iterations (2 minutes)
- Validates at least one task is running

#### Stage 8: Wait for Test Execution
```bash
./wait-for-test-execution.sh ${STACK_NAME} ${SERVICE_NAME}
```
- Delegates to monitoring script
- See [Script Implementation](#script-implementation-details)

#### Stage 9: Check Test Results
```bash
./check-test-results.sh ${STACK_NAME} ${SERVICE_NAME}
```
- Analyzes execution logs
- Distinguishes test failures from build errors
- See [Script Implementation](#script-implementation-details)

#### Stage 10: Extract Test Reports
```bash
./extract-test-reports.sh ${STACK_NAME} ${SERVICE_NAME}
```
- Copies reports from container/volumes
- See [Script Implementation](#script-implementation-details)

### Post Actions

#### Always Block
```groovy
always {
    echo "Pipeline Completed!!"
}
```
- Executes regardless of outcome
- Placeholder for cleanup actions

#### Failure Block
```groovy
failure {
    if (PREVIOUS_IMAGE?.trim()) {
        def envVars = "IMAGE_TAG=${PREVIOUS_IMAGE}"
        if (env.BASE_URL != null && env.BASE_URL.toString().trim() != "") {
            envVars = "BASE_URL=${env.BASE_URL} ${envVars}"
        }
        sh "${envVars} docker stack deploy -c docker-compose.yml ${STACK_NAME}"
    }
}
```
- Attempts rollback to previous image
- Only if previous image exists
- Preserves BASE_URL configuration

#### Success Block
```groovy
success {
    echo "✅ PMS Automation Tests executed successfully"
}
```
- Logs success message
- Can be extended for notifications

---

## Docker Configuration

### docker-compose.yml (Swarm Mode)

#### Service Definition
```yaml
services:
  pms-automation-test:
    image: ${IMAGE_TAG}
    networks:
      - pms-network
    environment:
      - browser=chrome
      - headless=true
      - windowMaximize=true
      - baseUrl=${BASE_URL:-}
      - waitTimeOutSeconds=30
    deploy:
      replicas: 1
      restart_policy:
        condition: none
      resources:
        limits:
          cpus: '0.5'
          memory: 1G
    volumes:
      - test-results:/app/reports/allure-results
      - test-reports:/app/reports/allure-report
```

**Key Features:**
- **Image substitution:** Uses `${IMAGE_TAG}` for version control
- **Environment variables:** Configurable test parameters
- **Restart policy:** `condition: none` - service exits after tests
- **Resource limits:** Prevents resource exhaustion
- **Volume mounts:** Persistent storage for reports

#### Network Configuration
```yaml
networks:
  pms-network:
    external: true
```
- Uses external overlay network
- Enables service-to-service communication
- Network must exist before deployment

#### Volume Configuration
```yaml
volumes:
  test-results:
  test-reports:
```
- Named volumes for persistence
- Survives container removal
- Accessible for report extraction

### docker-compose.standalone.yml

Differences from Swarm mode:
- Uses `container_name` instead of service name
- `restart: "no"` instead of `restart_policy`
- No `deploy` section (not Swarm-specific)
- Simpler for local development

---

## Script Implementation Details

### wait-for-test-execution.sh

#### Purpose
Monitors Docker Swarm service until test execution completes.

#### Algorithm
```bash
1. Initialize variables (MAX_WAIT=600s, SLEEP_INTERVAL=5s)
2. Capture container ID early (while running)
3. Loop until MAX_WAIT:
   a. Check running tasks count
   b. Update container ID if service running
   c. If no running tasks → break
   d. Check service status for completion states
   e. Sleep SLEEP_INTERVAL
4. Save final container ID to file
5. Report completion status
```

#### Container ID Capture Strategy
- **Early capture:** While service is running
- **Update during execution:** Refresh ID periodically
- **Final capture:** From stopped containers
- **Persistence:** Save to `/tmp/${SERVICE_FULL_NAME}_container_id.txt`

#### Completion Detection
- **Primary:** Count running tasks (`RUNNING_TASKS == 0`)
- **Secondary:** Check service status for `Complete|Shutdown|Failed`
- **Timeout:** 10 minutes maximum wait

### check-test-results.sh

#### Purpose
Analyzes test execution logs and determines success/failure.

#### Log Retrieval Strategy
1. **Method 1:** Container logs (if ID saved)
   ```bash
   docker logs ${CONTAINER_ID} --tail 2000
   ```
2. **Method 2:** Service logs (if service exists)
   ```bash
   docker service logs ${SERVICE_FULL_NAME} --tail 2000
   ```
3. **Method 3:** Find container by name pattern
   ```bash
   docker ps -a --filter "name=${SERVICE_FULL_NAME}"
   ```

#### Result Analysis
- **Extract build result:** `BUILD SUCCESS` or `BUILD FAILURE`
- **Extract test summary:** `Tests run: X, Failures: Y, Errors: Z`
- **Identify failed tests:** Parse error patterns
- **Distinguish failure types:**
  - Test failures (expected) → Continue pipeline
  - Build errors (unexpected) → Fail pipeline

#### Failure Classification Logic
```bash
if BUILD_FAILURE:
    if TEST_FAILURE_MSG exists:
        → Expected (tests ran, some failed)
    elif BUILD_ERROR exists:
        → Real failure (compilation/build error)
    elif TEST_SUMMARY exists:
        → Expected (tests ran, some failed)
    else:
        → Unknown (might be real failure)
```

#### Exit Codes
- **0:** Tests executed (success or test failures)
- **1:** Build/execution error

### extract-test-reports.sh

#### Purpose
Copies test reports from container or volumes to local filesystem.

#### Container Discovery Strategy
1. **Method 1:** Read saved container ID file
2. **Method 2:** Query service tasks
3. **Method 3:** Find by name pattern (stopped containers)
4. **Method 4:** Search all containers with service name

#### Report Extraction
```bash
# Allure results
docker cp ${CONTAINER_ID}:/app/reports/allure-results ./test-reports/
# Fallback to target directory
docker cp ${CONTAINER_ID}:/app/target/allure-results ./test-reports/

# Allure report
docker cp ${CONTAINER_ID}:/app/reports/allure-report ./test-reports/

# Surefire reports
docker cp ${CONTAINER_ID}:/app/target/surefire-reports ./test-reports/
```

#### Volume Fallback
If container not found:
```bash
# Create temporary container to access volume
docker run --rm \
  -v "${VOLUME_TEST_RESULTS}:/source" \
  -v "$(pwd)/test-reports:/dest" \
  alpine sh -c "cp -r /source/* /dest/"
```

#### Timeout Protection
All `docker cp` commands use `timeout 30` to prevent hanging.

---

## Network Architecture

### Overlay Network

**Type:** Docker Swarm overlay network  
**Driver:** `overlay`  
**Scope:** `swarm`  
**Purpose:** Multi-host networking for Swarm services

### Network Configuration

```yaml
networks:
  pms-network:
    external: true
```

**External network:**
- Created outside docker-compose.yml
- Shared across multiple stacks
- Enables service discovery

### Service Discovery

**DNS Resolution:**
- Services resolve by name: `admin-frontend`
- Stack prefix: `pms-admin_admin-frontend`
- Port mapping: Internal port `80` (not external `8085`)

**Why service name instead of localhost?**
- Services in overlay network use internal DNS
- `admin-frontend:80` resolves to service IP
- `localhost:8085` would point to container itself

### Network Setup

**Creation:**
```bash
docker network create --driver overlay --attachable pms-network
```

**Verification:**
```bash
docker network inspect pms-network
```

**Service Connection:**
- Services automatically connect on deployment
- No manual network attachment needed
- Services can communicate immediately

---

## Image Build Process

### Dockerfile Structure

#### Stage 1: Builder
```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean compile -B
```

**Purpose:**
- Download dependencies (cached layer)
- Compile source code
- Prepare artifacts for runtime

**Optimization:**
- Copy `pom.xml` first for dependency caching
- Dependencies layer cached unless `pom.xml` changes

#### Stage 2: Runtime
```dockerfile
FROM eclipse-temurin:21-jdk-jammy
# Install Chrome dependencies
# Install Chrome and ChromeDriver
# Install Maven
COPY --from=builder /app/target ./target
COPY --from=builder /app/src ./src
COPY --from=builder /app/pom.xml .
```

**Components:**
- Java 21 JDK (needed for `mvn clean test`)
- Chrome browser (latest stable)
- ChromeDriver (matching Chrome version)
- Maven (for test execution)

**Chrome Installation:**
- Uses Chrome for Testing API
- Fetches latest stable version
- Architecture-aware (amd64/arm64)
- Fallback version: `131.0.6778.85`

### Build Optimization

**Layer Caching:**
- Dependencies cached unless `pom.xml` changes
- Source code layer cached unless `src/` changes
- Chrome installation cached unless `CACHE_BUST` changes

**Multi-stage Benefits:**
- Smaller final image (no Maven builder tools)
- Faster builds (cached dependency layer)
- Security (minimal runtime dependencies)

### Environment Variable Handling

**CMD Implementation:**
```bash
CMD mvn clean test -B \
    -Dbrowser=${browser:-chrome} \
    -Dheadless=${headless:-true} \
    -DwindowMaximize=${windowMaximize:-true} \
    `[ -n "$baseUrl" ] && echo "-DbaseUrl=$baseUrl"` \
    -DwaitTimeOutSeconds=${waitTimeOutSeconds:-30}; \
    TEST_EXIT_CODE=$?; \
    mkdir -p /app/reports && \
    cp -r /app/target/allure-results /app/reports/ 2>/dev/null || true && \
    cp -r /app/target/allure-report /app/reports/ 2>/dev/null || true && \
    exit $TEST_EXIT_CODE
```

**Features:**
- Conditional `baseUrl` (only if set)
- Preserves exit code
- Copies reports even on failure
- Reports copied to volume mount location

---

## Service Lifecycle

### Deployment Lifecycle

```
1. Stack Deploy
   ↓
2. Service Created
   ↓
3. Task Scheduled
   ↓
4. Container Started
   ↓
5. CMD Executed (mvn clean test)
   ↓
6. Tests Execute
   ↓
7. Reports Copied to Volumes
   ↓
8. Container Exits
   ↓
9. Task Completes
   ↓
10. Service Remains (no restart)
```

### Container States

**Running:** Tests executing  
**Exited:** Tests completed  
**Failed:** Tests failed or error occurred  
**Complete:** Swarm task completed successfully

### Restart Policy

**Configuration:**
```yaml
restart_policy:
  condition: none
```

**Behavior:**
- Container does not restart on exit
- Service remains but no new tasks scheduled
- Allows for one-time test execution
- Prevents infinite restart loops

### Volume Persistence

**During Execution:**
- Reports written to `/app/reports/`
- Mounted to Docker volumes
- Persists after container exit

**After Container Exit:**
- Volumes remain accessible
- Reports can be extracted
- Volumes cleaned up with stack removal

---

## Error Handling & Recovery

### Pipeline Error Handling

#### Swarm Verification Failure
- **Detection:** Swarm state check fails
- **Action:** Pipeline fails immediately
- **Recovery:** Manual Swarm initialization required

#### Build Failure
- **Detection:** Docker build exits non-zero
- **Action:** Pipeline fails, no deployment
- **Recovery:** Fix Dockerfile/build issues

#### Deployment Failure
- **Detection:** Service doesn't start within timeout
- **Action:** Pipeline fails
- **Recovery:** Check logs, fix configuration

#### Test Execution Failure
- **Detection:** Service exits with error
- **Action:** Logs analyzed, results reported
- **Recovery:** Fix tests or application issues

### Rollback Mechanism

**Trigger:** Pipeline failure in post block  
**Process:**
1. Check if `PREVIOUS_IMAGE` exists
2. Redeploy stack with previous image
3. Preserve BASE_URL configuration

**Limitations:**
- Only works if previous image exists
- Requires previous deployment
- May not resolve underlying issues

### Script Error Handling

#### Timeout Protection
- All Docker commands use `timeout` wrapper
- Prevents hanging operations
- Default timeout: 30 seconds

#### Graceful Degradation
- Scripts try multiple methods
- Fallback to alternative approaches
- Continue execution when possible

#### Error Reporting
- Detailed error messages
- Context information provided
- Actionable suggestions

---

## Performance Considerations

### Build Performance

**Optimization Strategies:**
- Multi-stage builds reduce image size
- Layer caching speeds up rebuilds
- Dependency layer cached separately

**Build Time Factors:**
- Dependency download (first build)
- Chrome installation (cached)
- Source compilation (cached if unchanged)

### Execution Performance

**Resource Limits:**
```yaml
resources:
  limits:
    cpus: '0.5'
    memory: 1G
```

**Impact:**
- Prevents resource exhaustion
- Ensures fair resource allocation
- May slow down test execution

### Network Performance

**Overlay Network:**
- Service-to-service communication optimized
- DNS resolution cached
- Internal networking faster than external

**Considerations:**
- Network latency affects test execution
- Service discovery adds minimal overhead
- External URLs slower than internal

### Monitoring Performance

**Polling Intervals:**
- Service status: 2 seconds
- Test completion: 5 seconds
- Balance between responsiveness and load

**Timeout Values:**
- Service startup: 2 minutes
- Test execution: 10 minutes
- Report extraction: 30 seconds per operation

---

## Security Considerations

### Credential Management

**Jenkins Credentials:**
- Stored in Jenkins credentials store
- Not exposed in logs or code
- Encrypted at rest

**Docker Hub Authentication:**
- Personal Access Token (PAT)
- Not stored in images
- Authenticated per build

### Container Security

**Base Images:**
- Official images from trusted sources
- Regular security updates
- Minimal attack surface

**Runtime:**
- Non-root user (if configured)
- Minimal required permissions
- Network isolation via overlay

### Network Security

**Overlay Network:**
- Isolated from host network
- Service-to-service only
- No external exposure

---

## Future Enhancements

### Potential Improvements

1. **Parallel Test Execution**
   - Multiple replicas
   - Test sharding
   - Faster completion

2. **Report Publishing**
   - Automatic Allure report generation
   - Integration with reporting tools
   - Historical trend analysis

3. **Notification Integration**
   - Slack/Teams notifications
   - Email alerts
   - Custom webhooks

4. **Advanced Monitoring**
   - Prometheus metrics
   - Grafana dashboards
   - Real-time status updates

5. **Resource Optimization**
   - Dynamic resource allocation
   - Auto-scaling based on load
   - Cost optimization

---

## Appendix

### Environment Variable Reference

| Variable | Source | Default | Purpose |
|----------|--------|---------|---------|
| `IMAGE_TAG` | Jenkins/Manual | Required | Docker image tag |
| `BASE_URL` | Jenkins/Manual | Properties file | Application URL |
| `browser` | docker-compose | `chrome` | Browser selection |
| `headless` | docker-compose | `true` | Headless mode |
| `windowMaximize` | docker-compose | `true` | Window maximization |
| `waitTimeOutSeconds` | docker-compose | `30` | Selenium timeout |

### Docker Commands Reference

```bash
# Swarm Management
docker swarm init
docker swarm leave --force
docker node ls

# Stack Management
docker stack deploy -c docker-compose.yml pms-automation
docker stack services pms-automation
docker stack rm pms-automation

# Service Management
docker service ls
docker service ps pms-automation_pms-automation-test
docker service logs pms-automation_pms-automation-test --follow
docker service inspect pms-automation_pms-automation-test

# Network Management
docker network create --driver overlay pms-network
docker network ls
docker network inspect pms-network
docker network rm pms-network

# Volume Management
docker volume ls
docker volume inspect pms-automation_test-results
docker volume rm pms-automation_test-results
```

### File Structure

```
PMS_AutomationTest/
├── Jenkinsfile                    # CI/CD pipeline
├── Dockerfile                     # Image build definition
├── docker-compose.yml             # Swarm deployment
├── docker-compose.standalone.yml  # Standalone deployment
├── wait-for-test-execution.sh     # Execution monitor
├── check-test-results.sh          # Results analyzer
├── extract-test-reports.sh       # Report extractor
├── setup-shared-network.sh        # Network setup
└── check-network.sh              # Network diagnostics
```

---

## References

- [Docker Swarm Documentation](https://docs.docker.com/engine/swarm/)
- [Jenkins Pipeline Documentation](https://www.jenkins.io/doc/book/pipeline/)
- [Docker Compose Reference](https://docs.docker.com/compose/compose-file/)
- [Allure Framework](https://docs.qameta.io/allure/)

