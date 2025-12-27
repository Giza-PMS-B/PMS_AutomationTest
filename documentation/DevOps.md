# DevOps Documentation - PMS Automation Test

## Overview

Containerized test automation project deployed to Docker Swarm via Jenkins CI/CD pipeline. The pipeline builds Docker images, deploys them to Swarm, executes tests, and monitors results.

**Components:**
- `Dockerfile`: Multi-stage build (Maven builder + JRE runtime with Chrome)
- `docker-compose.yml`: Docker Swarm service definition
- `Jenkinsfile`: CI/CD pipeline definition
- `.dockerignore`: Optimizes Docker build context

**Architecture Flow:**
```
Jenkins → Build Image → Deploy to Swarm → Execute Tests → Collect Results → Cleanup
```

---

## Prerequisites

### System Requirements
- Docker Engine 20.10+ with Swarm mode enabled
- Jenkins 2.400+ with Docker plugin
- Docker Hub account (or private registry)
- Git repository access

### Jenkins Credentials
1. **GitHub PAT** (`github-pat-wagih`) - For code checkout
2. **Docker Hub PAT** (`Docker-PAT`) - For Docker image authentication

### Docker Swarm Setup
```bash
# Initialize Swarm
docker swarm init

# Verify Swarm status
docker info --format '{{.Swarm.LocalNodeState}}'
# Should output: active
```

---

## Docker Setup

### Dockerfile Structure

**Multi-stage build:**

#### Stage 1: Builder
- Base: `maven:3.9-eclipse-temurin-21`
- Purpose: Download dependencies and compile code

#### Stage 2: Runtime
- Base: `eclipse-temurin:21-jre-jammy`
- Components: Java 21 JRE, Chrome, ChromeDriver, Maven
- Command: `mvn clean test -B` with system properties

### Building the Image
```bash
# Build locally
docker build -t wagihh/pms-automation-test:latest .

# Build with specific tag
docker build -t wagihh/pms-automation-test:1.0.0 .
```

**Image Components:**
| Component | Version | Purpose |
|-----------|---------|---------|
| Java | 21 | Runtime environment |
| Maven | 3.9+ | Build and test execution |
| Chrome | Latest Stable | Browser for Selenium tests |
| ChromeDriver | Matching Chrome | WebDriver for Chrome automation |

---

## Docker Swarm Deployment

### docker-compose.yml Configuration

```yaml
services:
  pms-automation-test:
    image: ${IMAGE_TAG}
    networks:
      - pms-net
    environment:
      - browser=chrome
      - headless=true
      - windowMaximize=true
      - baseUrl=${BASE_URL:-http://admin-frontend:80/}
      - waitTimeOutSeconds=30
    deploy:
      replicas: 1
      restart_policy:
        condition: none
```

### Environment Variables
- `browser`: chrome, firefox, edge (default: chrome)
- `headless`: true/false (default: true)
- `windowMaximize`: true/false (default: true)
- `baseUrl`: Application URL (default: `http://admin-frontend:80/`)
- `waitTimeOutSeconds`: Selenium timeout (default: 30)

### Network Configuration
- **Network**: `pms-net` (overlay driver)
- **Service Discovery**: Docker Swarm DNS
- **Frontend Access**: `http://admin-frontend:80/` (uses internal service name and port)

**Why service name instead of localhost?**
Services in the same overlay network communicate using service names. Docker Swarm DNS resolves `admin-frontend` to the service IP automatically.

### Volumes
- `test-results`: Stores Allure test results
- `test-reports`: Stores generated Allure reports

### Manual Deployment
```bash
# Set environment variables
export IMAGE_TAG=wagihh/pms-automation-test:latest
export BASE_URL=http://admin-frontend:80/

# Ensure network exists
docker network create --driver overlay pms-net 2>/dev/null || true

# Deploy stack
docker stack deploy -c docker-compose.yml pms-automation

# Monitor
docker service logs pms-automation_pms-automation-test --follow
docker service ps pms-automation_pms-automation-test

# Remove stack
docker stack rm pms-automation
```

### Service Lifecycle
1. **Deployment**: Service starts and runs `mvn clean test`
2. **Execution**: Tests run against configured `baseUrl`
3. **Completion**: Service exits (restart_policy: none)
4. **Cleanup**: Service removed after completion

---

## Jenkins CI/CD Pipeline

### Pipeline Stages

1. **Checkout** - Clone from GitHub (`devops` branch)
2. **Verify Swarm** - Validate Swarm mode is active
3. **Docker Login** - Authenticate with Docker Hub
4. **Save Previous Image** - Capture current image for rollback
5. **Build Image** - Build `${IMAGE_NAME}:${BUILD_NUMBER}` and tag as `latest`
6. **Ensure Network** - Create `pms-net` if missing
7. **Deploy** - Deploy stack `pms-automation` with service `pms-automation-test`
8. **Wait for Tests** - Monitor execution (max 10 minutes, checks every 10s)
9. **Check Results** - Analyze logs and exit status
10. **Cleanup** - Remove service (always)

### Post Actions
- **Always**: Remove Docker Swarm service
- **On Failure**: Attempt rollback to previous image
- **On Success**: Log success message

### Pipeline Variables
| Variable | Default | Description |
|----------|---------|-------------|
| `IMAGE_NAME` | `wagihh/pms-automation-test` | Docker image name |
| `STACK_NAME` | `pms-automation` | Docker Swarm stack name |
| `SERVICE_NAME` | `pms-automation-test` | Service name in stack |
| `BASE_URL` | `http://localhost:8085/` | Application URL |

### Overriding BASE_URL

**In Jenkinsfile:**
```groovy
environment {
    BASE_URL = "http://admin-frontend:80/"
}
```

**In Jenkins Pipeline Configuration:**
Add as environment variable in pipeline settings

---

## Configuration

### Application URL Options

#### Option 1: Service Name (Same Swarm) - Recommended
```yaml
baseUrl: http://admin-frontend:80/
```
- Use when frontend is in the same Docker Swarm
- Uses Docker Swarm DNS resolution
- Internal networking (faster, more reliable)
- Uses internal port `80`, not external port `8085`

#### Option 2: Host Gateway (External Host)
```yaml
baseUrl: http://host.docker.internal:8085/
```
- Use when frontend runs on host machine
- Works on Docker Desktop
- For Linux Swarm, use host IP address

#### Option 3: External URL
```yaml
baseUrl: http://your-domain.com:8085/
```
- Use for external applications
- Requires network connectivity

### Browser Configuration
Supported: `chrome` (default), `firefox`, `edge`

### Headless Mode
- `headless: true` - Recommended for CI/CD (no GUI)
- `headless: false` - Useful for debugging (shows browser)

---

## Troubleshooting

### Common Issues

#### 1. Docker Swarm Not Active
**Error**: `Docker Swarm is not active`

**Solution**:
```bash
docker swarm init
```

#### 2. Network Not Found
**Error**: `network pms-net not found`

**Solution**:
```bash
docker network create --driver overlay pms-net
```

#### 3. Cannot Connect to Frontend
**Error**: Connection timeout or "Connection refused"

**Diagnosis**:
```bash
# Verify frontend service is running
docker service ls | grep admin-frontend

# Check service status
docker service ps admin-frontend

# Verify both services on same network
docker network inspect pms-net
```

**Solutions**:
- Verify `admin-frontend` service is running
- Check `baseUrl` uses service name (`admin-frontend:80`) not `localhost`
- Ensure both services are on `pms-net` network
- Verify port is internal (`80`) not external (`8085`)

#### 4. Tests Timeout
**Error**: Pipeline times out waiting for tests (10 minutes)

**Solutions**:
- Check logs: `docker service logs pms-automation_pms-automation-test --tail 500`
- Verify application is accessible
- Increase `MAX_WAIT` in Jenkinsfile if needed
- Check if tests are stuck

#### 5. Image Build Fails
**Error**: Maven dependencies download fails

**Solutions**:
- Check internet connectivity
- Verify Maven repository access
- Review `.dockerignore` includes `pom.xml`

### Debug Commands

```bash
# Service management
docker service ps pms-automation_pms-automation-test
docker service logs pms-automation_pms-automation-test --tail 100
docker service logs pms-automation_pms-automation-test --follow
docker service inspect pms-automation_pms-automation-test

# Network debugging
docker network inspect pms-net
docker network ls

# Stack management
docker stack services pms-automation
docker stack rm pms-automation
```

### Log Analysis

Test execution logs include:
- Maven build output
- Test execution progress
- Selenium WebDriver logs
- Test results summary
- Error messages and stack traces

**Access logs:**
```bash
docker service logs pms-automation_pms-automation-test --follow
docker service logs pms-automation_pms-automation-test --tail 500
```

---

## Best Practices

### Image Management
- Use build numbers for image tags (`${BUILD_NUMBER}`)
- Tag as `latest` for convenience
- Clean up old images periodically

### Network Configuration
- Use service names for internal communication (`admin-frontend:80`)
- Use overlay networks for service isolation
- Avoid exposing test services publicly

### Resource Management
- Set appropriate CPU/memory limits
- Monitor resource usage during test execution
- Clean up services after completion

### Pipeline Optimization
- Leverage Docker layer caching for dependencies
- Use multi-stage builds to reduce image size
- Fail fast on critical errors

### Security
- Use Jenkins credentials store for sensitive data
- Use overlay networks for service isolation
- Run containers with minimal required permissions

---

## Quick Reference

### Deployment Commands
```bash
# Deploy
export IMAGE_TAG=wagihh/pms-automation-test:latest
export BASE_URL=http://admin-frontend:80/
docker stack deploy -c docker-compose.yml pms-automation

# Monitor
docker service logs pms-automation_pms-automation-test --follow

# Remove
docker stack rm pms-automation
```

### Key Files
- `Dockerfile` - Image build definition
- `docker-compose.yml` - Swarm service definition
- `Jenkinsfile` - CI/CD pipeline
- `.dockerignore` - Build context exclusions

### Important URLs
- Default baseUrl: `http://admin-frontend:80/`
- Service name: `pms-automation-test`
- Stack name: `pms-automation`
- Network: `pms-net`
