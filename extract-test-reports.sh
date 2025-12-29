#!/bin/bash

# Script to extract test reports from Docker Swarm container
# Usage: extract-test-reports.sh <STACK_NAME> <SERVICE_NAME>

STACK_NAME=${1:-pms-automation}
SERVICE_NAME=${2:-pms-automation-test}

# Create reports directory
mkdir -p test-reports

# Find the container that ran the tests from Docker Swarm service
SERVICE_FULL_NAME="${STACK_NAME}_${SERVICE_NAME}"
CONTAINER_ID_FILE="/tmp/${SERVICE_FULL_NAME}_container_id.txt"

echo "Finding container for service: ${SERVICE_FULL_NAME}"

CONTAINER_ID=""

# Method 1: Try to read container ID from file saved by wait script (MOST RELIABLE - current run)
if [ -f "$CONTAINER_ID_FILE" ]; then
  SAVED_CONTAINER_ID=$(cat "$CONTAINER_ID_FILE" 2>/dev/null | head -1 | tr -d '\n\r\t ' | grep -oE '^[a-f0-9]{12,64}$' || echo "")
  if [ -n "$SAVED_CONTAINER_ID" ]; then
    # Verify the container still exists and check its creation time
    if docker ps -a --format "{{.ID}}" | grep -q "^${SAVED_CONTAINER_ID}$"; then
      CREATED_TIME=$(docker inspect "$SAVED_CONTAINER_ID" --format='{{.Created}}' 2>/dev/null || echo "")
      echo "Using saved container ID: $SAVED_CONTAINER_ID (Created: ${CREATED_TIME})"
      CONTAINER_ID="$SAVED_CONTAINER_ID"
    else
      echo "⚠️ Saved container ID ($SAVED_CONTAINER_ID) no longer exists, will find most recent container"
    fi
  fi
fi

# Method 2: Get MOST RECENT container from service tasks (sorted by creation time)
if [ -z "$CONTAINER_ID" ]; then
  # Check if service still exists before querying
  if docker service ls --format "{{.Name}}" 2>/dev/null | grep -q "^${SERVICE_FULL_NAME}$"; then
    echo "Finding most recent container from service tasks..."
    # Get all task IDs, then find containers, sort by creation time (newest first)
    TASK_IDS=$(timeout 10 docker service ps ${SERVICE_FULL_NAME} --format "{{.ID}}" --no-trunc 2>/dev/null || echo "")
    
    if [ -n "$TASK_IDS" ]; then
      # Try to find container from most recent task
      for TASK_ID in $TASK_IDS; do
        TASK_CONTAINER=$(docker ps -a --filter "label=com.docker.swarm.task.id=${TASK_ID}" --format "{{.ID}}" | head -1)
        if [ -n "$TASK_CONTAINER" ]; then
          CONTAINER_ID="$TASK_CONTAINER"
          echo "Found container from task: $TASK_ID -> $CONTAINER_ID"
          break
        fi
      done
      
      # If still not found, try by name pattern and get most recent
      if [ -z "$CONTAINER_ID" ]; then
        echo "Finding most recent container by name pattern..."
        # Get containers sorted by creation time (newest first) - format: ID|CreatedAt
        CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}|{{.CreatedAt}}" | \
          sort -t'|' -k2 -r | head -1 | cut -d'|' -f1)
      fi
    fi
  else
    echo "Service ${SERVICE_FULL_NAME} has been removed - searching stopped containers directly"
  fi
fi

# Method 3: Find MOST RECENT stopped container with the service name
if [ -z "$CONTAINER_ID" ]; then
  echo "Finding most recent stopped container..."
  # Sort by CreatedAt (newest first), get first one
  CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}|{{.Status}}|{{.CreatedAt}}" | \
    grep -E "Exited|Stopped|Complete" | sort -t'|' -k3 -r | head -1 | cut -d'|' -f1)
fi

# Method 4: Last resort - get most recent container by creation time
if [ -z "$CONTAINER_ID" ]; then
  echo "Finding most recent container (last resort)..."
  CONTAINER_ID=$(docker ps -a --format "{{.ID}}|{{.Names}}|{{.CreatedAt}}" | \
    grep "${SERVICE_FULL_NAME}" | sort -t'|' -k3 -r | head -1 | cut -d'|' -f1)
fi

if [ -n "$CONTAINER_ID" ]; then
  # Show container info for verification
  CONTAINER_CREATED=$(docker inspect $CONTAINER_ID --format='{{.Created}}' 2>/dev/null || echo "unknown")
  CONTAINER_STATUS=$(docker inspect $CONTAINER_ID --format='{{.State.Status}}' 2>/dev/null || echo "unknown")
  echo "Found container: $CONTAINER_ID"
  echo "  Created: $CONTAINER_CREATED"
  echo "  Status: $CONTAINER_STATUS"
  echo "Extracting test reports..."
  
  # Verify container still exists before trying to copy
  if ! docker ps -a --format "{{.ID}}" | grep -q "^${CONTAINER_ID}$"; then
    echo "⚠️ Container ${CONTAINER_ID} no longer exists, trying to find most recent alternative..."
    CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}|{{.CreatedAt}}" | \
      sort -t'|' -k2 -r | head -1 | cut -d'|' -f1)
    if [ -n "$CONTAINER_ID" ]; then
      echo "Using alternative container: $CONTAINER_ID"
    fi
  fi
  
  if [ -n "$CONTAINER_ID" ]; then
    # Copy reports from locations defined in Dockerfile
    # Priority: /app/reports/* (where Dockerfile saves them) then /app/target/* (fallback)
    
    echo "Copying merged allure-results (EN + AR combined)..."
    timeout 30 docker cp ${CONTAINER_ID}:/app/reports/allure-results ./test-reports/ 2>/dev/null && \
      echo "✅ Copied merged allure-results" || \
      (timeout 30 docker cp ${CONTAINER_ID}:/app/target/allure-results ./test-reports/ 2>/dev/null && \
       echo "✅ Copied allure-results from target" || \
       echo "⚠️ Could not find allure-results")
    
    echo "Copying Allure report..."
    timeout 30 docker cp ${CONTAINER_ID}:/app/reports/allure-report ./test-reports/ 2>/dev/null && \
      echo "✅ Copied allure-report" || \
      (timeout 30 docker cp ${CONTAINER_ID}:/app/target/allure-report ./test-reports/ 2>/dev/null && \
       echo "✅ Copied allure-report from target" || \
       echo "⚠️ Allure report not found")
    
    echo "Copying EN test results..."
    timeout 30 docker cp ${CONTAINER_ID}:/app/reports/en-results ./test-reports/en-results 2>/dev/null && \
      echo "✅ Copied en-results" || echo "⚠️ Could not find en-results"
    
    echo "Copying AR test results..."
    timeout 30 docker cp ${CONTAINER_ID}:/app/reports/ar-results ./test-reports/ar-results 2>/dev/null && \
      echo "✅ Copied ar-results" || echo "⚠️ Could not find ar-results"
    
    echo "Copying Maven surefire reports..."
    timeout 30 docker cp ${CONTAINER_ID}:/app/target/surefire-reports ./test-reports/ 2>/dev/null && \
      echo "✅ Copied surefire-reports" || \
      echo "⚠️ Could not find surefire-reports"
  fi
  
  echo ""
  echo "✅ Test reports extracted successfully"
  echo ""
  echo "Available reports:"
  ls -la ./test-reports/ || echo "No reports found"
  echo ""
  echo "═══════════════════════════════════════════════════════════════"
  echo "📁 TEST REPORTS LOCATION:"
  echo "═══════════════════════════════════════════════════════════════"
  if [ -n "$WORKSPACE" ]; then
    echo "Jenkins Workspace: ${WORKSPACE}/test-reports"
  else
    echo "Current Directory: $(pwd)/test-reports"
  fi
  echo ""
  echo "To access reports:"
  echo "  cd test-reports"
  echo "  ls -la"
  echo "═══════════════════════════════════════════════════════════════"
else
  echo "⚠️ Container not found. Attempting to extract from Docker volumes..."
  
  # Try to extract from volumes using a temporary container
  VOLUME_TEST_RESULTS="${STACK_NAME}_test-results"
  VOLUME_TEST_REPORTS="${STACK_NAME}_test-reports"
  
  # Check if volumes exist
  if docker volume ls --format "{{.Name}}" | grep -q "^${VOLUME_TEST_RESULTS}$"; then
    echo "Found volume: ${VOLUME_TEST_RESULTS}"
    # Create a temporary container to access the volume
    TEMP_CONTAINER="temp-extract-$(date +%s)"
    docker run --rm \
      -v "${VOLUME_TEST_RESULTS}:/source" \
      -v "$(pwd)/test-reports:/dest" \
      alpine sh -c "cp -r /source/* /dest/ 2>/dev/null || true" 2>/dev/null && \
      echo "✅ Extracted reports from volume: ${VOLUME_TEST_RESULTS}" || \
      echo "⚠️ Could not extract from volume: ${VOLUME_TEST_RESULTS}"
  fi
  
  if docker volume ls --format "{{.Name}}" | grep -q "^${VOLUME_TEST_REPORTS}$"; then
    echo "Found volume: ${VOLUME_TEST_REPORTS}"
    TEMP_CONTAINER="temp-extract-$(date +%s)"
    docker run --rm \
      -v "${VOLUME_TEST_REPORTS}:/source" \
      -v "$(pwd)/test-reports:/dest" \
      alpine sh -c "cp -r /source/* /dest/ 2>/dev/null || true" 2>/dev/null && \
      echo "✅ Extracted reports from volume: ${VOLUME_TEST_REPORTS}" || \
      echo "⚠️ Could not extract from volume: ${VOLUME_TEST_REPORTS}"
  fi
  
  # List available volumes for debugging
  echo ""
  echo "Available volumes:"
  docker volume ls --filter "name=${STACK_NAME}" --format "{{.Name}}" || echo "No volumes found"
  echo ""
  echo "To manually inspect volumes:"
  echo "  docker volume inspect ${VOLUME_TEST_RESULTS}"
  echo "  docker volume inspect ${VOLUME_TEST_REPORTS}"
fi

# Final check - list what was extracted
echo ""
echo "═══════════════════════════════════════════════════════════════"
echo "📁 EXTRACTED TEST REPORTS:"
echo "═══════════════════════════════════════════════════════════════"
if [ -d "./test-reports" ] && [ "$(ls -A ./test-reports 2>/dev/null)" ]; then
  echo "✅ Reports found:"
  ls -la ./test-reports/
else
  echo "⚠️ No reports were extracted"
fi
echo "═══════════════════════════════════════════════════════════════"

