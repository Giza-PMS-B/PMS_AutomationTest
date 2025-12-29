# User Scripts Documentation - DevOps

This document describes the user-facing scripts and how to use them for the PMS Automation Test DevOps pipeline.

## Table of Contents
1. [Manual Results Extraction](#manual-results-extraction)
2. [Pipeline Scripts Overview](#pipeline-scripts-overview)
3. [Environment Variables](#environment-variables)
4. [Troubleshooting](#troubleshooting)

---

## Manual Results Extraction

### `manual-extract-results.sh`

**Purpose**: Extract test results manually when the pipeline stops or fails.

**Usage**:
```bash
# Basic usage (uses default stack and service names)
./manual-extract-results.sh

# With custom stack and service names
./manual-extract-results.sh <STACK_NAME> <SERVICE_NAME>

# Example
./manual-extract-results.sh pms-automation pms-automation-test
```

**What it does**:
1. Finds the most recent test container (from current run if available)
2. Shows container details (ID, creation time, status, exit code)
3. Extracts test logs to `manual-results/test-logs.txt`
4. Copies all test reports:
   - Merged Allure results (EN + AR combined)
   - Separate EN test results
   - Separate AR test results
   - Allure HTML report
   - Maven Surefire reports
5. Checks Docker volumes as fallback
6. Verifies what was extracted

**Output Location**: `./manual-results/`

**Viewing Reports**:
```bash
# View logs
cat manual-results/test-logs.txt

# View Allure report
cd manual-results/allure-report
python3 -m http.server 8089
# Then open: http://localhost:8089
```

**When to use**:
- Pipeline stopped unexpectedly
- Need to extract results from a specific container
- Debugging test execution issues
- Container finished but pipeline didn't proceed

---

## Pipeline Scripts Overview

These scripts are used automatically by the Jenkins pipeline but can also be run manually.

### `wait-for-test-execution.sh`

**Purpose**: Wait for test execution to complete in Docker Swarm.

**Usage**:
```bash
./wait-for-test-execution.sh <STACK_NAME> <SERVICE_NAME>
```

**Parameters**:
- `STACK_NAME`: Docker Swarm stack name (default: `pms-automation`)
- `SERVICE_NAME`: Service name (default: `pms-automation-test`)

**Behavior**:
- Waits up to 30 minutes (1800 seconds) for tests to complete
- Checks every 5 seconds for container status
- Detects when container exits
- Captures container ID for later use
- Always exits with code 0 when container finishes (allows pipeline to continue)

**Output**:
- Saves container ID to `/tmp/<STACK_NAME>_<SERVICE_NAME>_container_id.txt`
- Shows progress every 30 seconds
- Reports container exit code

---

### `check-test-results.sh`

**Purpose**: Check and display test results from Docker Swarm service.

**Usage**:
```bash
./check-test-results.sh <STACK_NAME> <SERVICE_NAME>
```

**What it does**:
1. Retrieves container logs (up to 2000 lines)
2. Shows service status
3. Extracts Maven build results
4. Shows test summary (tests run, failures, errors)
5. Lists failed tests
6. Shows detailed error messages
7. Distinguishes between test failures (expected) and build errors (critical)

**Output**: Console output with test results summary

---

### `extract-test-reports.sh`

**Purpose**: Extract test reports from Docker Swarm container.

**Usage**:
```bash
./extract-test-reports.sh <STACK_NAME> <SERVICE_NAME>
```

**What it extracts**:
- Allure results (merged EN + AR)
- Allure HTML report
- EN test results (separate)
- AR test results (separate)
- Maven Surefire reports

**Output Location**: `./test-reports/`

**Features**:
- Finds most recent container automatically
- Tries multiple methods to locate container
- Falls back to Docker volumes if container not found
- Shows what was extracted

---

## Environment Variables

### Docker Compose Environment Variables

Set these in `docker-compose.yml` or via environment variables:

| Variable | Default | Description |
|----------|---------|-------------|
| `browser` | `chrome` | Browser to use (chrome, firefox, edge) |
| `headless` | `true` | Run browser in headless mode |
| `windowMaximize` | `false` | Maximize browser window (if true, overrides windowSize) |
| `windowSize` | `1920x1080` | Window size format: "1920x1080" or "1920,1080" |
| `baseUrl` | (empty) | Base URL for tests (uses properties file if empty) |
| `waitTimeOutSeconds` | `30` | Wait timeout for Selenium operations |

### Jenkins Environment Variables

Set in Jenkinsfile or Jenkins UI:

| Variable | Description |
|----------|-------------|
| `BASE_URL` | Base URL for application under test |
| `IMAGE_NAME` | Docker image name (default: `wagihh/pms-automation-test`) |
| `STACK_NAME` | Docker Swarm stack name (default: `pms-automation`) |
| `SERVICE_NAME` | Service name (default: `pms-automation-test`) |

---

## Troubleshooting

### Container Not Found

**Problem**: Scripts can't find the test container.

**Solutions**:
1. Check if container exists:
   ```bash
   docker ps -a --filter "name=pms-automation_pms-automation-test"
   ```

2. Use manual extraction script:
   ```bash
   ./manual-extract-results.sh
   ```

3. Check Docker Swarm service:
   ```bash
   docker service ps pms-automation_pms-automation-test
   ```

### Tests Taking Too Long

**Problem**: Tests exceed the 30-minute timeout.

**Solutions**:
1. Increase timeout in `wait-for-test-execution.sh`:
   ```bash
   MAX_WAIT=3600  # 60 minutes
   ```

2. Check container logs to see if tests are stuck:
   ```bash
   docker logs <CONTAINER_ID> --tail 100
   ```

### No Reports Extracted

**Problem**: Reports directory is empty after extraction.

**Solutions**:
1. Check if container has reports:
   ```bash
   docker exec <CONTAINER_ID> ls -la /app/reports/
   ```

2. Check Docker volumes:
   ```bash
   docker volume ls | grep pms-automation
   docker volume inspect pms-automation_test-results
   ```

3. Verify container finished successfully:
   ```bash
   docker inspect <CONTAINER_ID> --format='{{.State.ExitCode}}'
   ```

### Container ID File Issues

**Problem**: Container ID not saved or empty.

**Solutions**:
1. Check saved container ID:
   ```bash
   cat /tmp/pms-automation_pms-automation-test_container_id.txt
   ```

2. Manually find container:
   ```bash
   docker ps -a --filter "name=pms-automation_pms-automation-test" --format "{{.ID}}"
   ```

3. Use manual extraction script (handles this automatically)

---

## Quick Reference

### Extract Results Manually
```bash
./manual-extract-results.sh
```

### Check Test Status
```bash
docker service ps pms-automation_pms-automation-test
docker logs <CONTAINER_ID> --tail 100
```

### View Extracted Reports
```bash
cd manual-results/allure-report
python3 -m http.server 8089
# Open: http://localhost:8089
```

### Clean Up Old Containers
```bash
docker container prune -f
docker volume prune -f  # Be careful - removes unused volumes
```

---

## Notes

- All scripts work with **stopped/exited containers** - you can extract results even after container finishes
- Container IDs are saved to `/tmp/` for reuse between scripts
- Reports are extracted to `./test-reports/` (pipeline) or `./manual-results/` (manual)
- Docker volumes persist reports even if container is removed


