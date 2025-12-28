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

# Method 1: Try to read container ID from file saved by wait script
if [ -f "$CONTAINER_ID_FILE" ]; then
  SAVED_CONTAINER_ID=$(cat "$CONTAINER_ID_FILE" 2>/dev/null | tr -d '\n' | tr -d ' ')
  if [ -n "$SAVED_CONTAINER_ID" ]; then
    # Verify the container still exists
    if docker ps -a --format "{{.ID}}" | grep -q "^${SAVED_CONTAINER_ID}$"; then
      CONTAINER_ID="$SAVED_CONTAINER_ID"
      echo "Using saved container ID: $CONTAINER_ID"
    fi
  fi
fi

# Method 2: Get container ID from service task inspection (with timeout, only if service exists)
if [ -z "$CONTAINER_ID" ]; then
  # Check if service still exists before querying
  if docker service ls --format "{{.Name}}" 2>/dev/null | grep -q "^${SERVICE_FULL_NAME}$"; then
    echo "Trying to find container from service tasks..."
    TASK_ID=$(timeout 10 docker service ps ${SERVICE_FULL_NAME} --format "{{.ID}}" --no-trunc 2>/dev/null | head -1 || echo "")
    
    if [ -n "$TASK_ID" ]; then
      echo "Found task ID: ${TASK_ID}"
      
      # Try to get container ID from task labels
      CONTAINER_ID=$(docker ps -a --filter "label=com.docker.swarm.task.id=${TASK_ID}" --format "{{.ID}}" | head -1)
      
      # Find by service name pattern (Docker Swarm format: stack_service.slot.random)
      if [ -z "$CONTAINER_ID" ]; then
        echo "Trying to find container by name pattern..."
        CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1)
      fi
    fi
  else
    echo "Service ${SERVICE_FULL_NAME} has been removed - searching stopped containers directly"
  fi
fi

# Method 3: Find any stopped container with the service name
if [ -z "$CONTAINER_ID" ]; then
  echo "Trying to find any stopped container with service name..."
  CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}\t{{.Status}}" | grep -E "Exited|Stopped|Complete" | head -1 | cut -f1)
fi

# Method 4: Last resort - try to find any container with the service name
if [ -z "$CONTAINER_ID" ]; then
  echo "Trying last resort method - finding any container with service name..."
  CONTAINER_ID=$(docker ps -a --format "{{.ID}}\t{{.Names}}" | grep "${SERVICE_FULL_NAME}" | head -1 | cut -f1)
fi

if [ -n "$CONTAINER_ID" ]; then
  echo "Found container: $CONTAINER_ID"
  echo "Extracting test reports..."
  
  # Verify container still exists before trying to copy
  if ! docker ps -a --format "{{.ID}}" | grep -q "^${CONTAINER_ID}$"; then
    echo "⚠️ Container ${CONTAINER_ID} no longer exists, trying to find alternative..."
    CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1)
  fi
  
  if [ -n "$CONTAINER_ID" ]; then
    # Copy Allure results (with timeout protection)
    timeout 30 docker cp ${CONTAINER_ID}:/app/reports/allure-results ./test-reports/ 2>/dev/null || \
    timeout 30 docker cp ${CONTAINER_ID}:/app/target/allure-results ./test-reports/ 2>/dev/null || \
    echo "⚠️ Could not find allure-results"
    
    # Copy Allure report (if generated)
    timeout 30 docker cp ${CONTAINER_ID}:/app/reports/allure-report ./test-reports/ 2>/dev/null || \
    timeout 30 docker cp ${CONTAINER_ID}:/app/target/allure-report ./test-reports/ 2>/dev/null || \
    echo "⚠️ Allure report not found (may need to generate with: mvn allure:report)"
    
    # Copy Maven surefire reports
    timeout 30 docker cp ${CONTAINER_ID}:/app/target/surefire-reports ./test-reports/ 2>/dev/null || \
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


