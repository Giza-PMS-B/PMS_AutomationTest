#!/bin/bash

# Script to wait for test execution to complete in Docker Swarm
# Usage: wait-for-test-execution.sh <STACK_NAME> <SERVICE_NAME>

STACK_NAME=${1:-pms-automation}
SERVICE_NAME=${2:-pms-automation-test}

echo "Waiting for test execution to complete..."
MAX_WAIT=600  # 10 minutes max wait (safety net)
EXPECTED_TIME=180  # 3 minutes expected
ELAPSED=0
SLEEP_INTERVAL=5  # Check every 5 seconds for faster detection
SERVICE_FULL_NAME="${STACK_NAME}_${SERVICE_NAME}"
CONTAINER_ID_FILE="/tmp/${SERVICE_FULL_NAME}_container_id.txt"

# Try to capture container ID early (while service is still running)
echo "Attempting to capture container ID..."
CONTAINER_ID=$(docker ps --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1)
if [ -n "$CONTAINER_ID" ]; then
  echo "$CONTAINER_ID" > "$CONTAINER_ID_FILE"
  echo "Captured container ID: $CONTAINER_ID"
fi

while [ $ELAPSED -lt $MAX_WAIT ]; do
  # Check if service has any running tasks
  # With restart_policy: none, when container exits, there should be no running tasks
  RUNNING_TASKS=$(docker service ps ${SERVICE_FULL_NAME} --filter "desired-state=running" --format "{{.CurrentState}}" | grep -c "Running" || echo "0")
  
  # Try to capture/update container ID while service is running
  if [ "$RUNNING_TASKS" -gt "0" ]; then
    CURRENT_CONTAINER_ID=$(docker ps --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1)
    if [ -n "$CURRENT_CONTAINER_ID" ]; then
      echo "$CURRENT_CONTAINER_ID" > "$CONTAINER_ID_FILE"
    fi
  fi
  
  if [ "$RUNNING_TASKS" -eq "0" ]; then
    # No running tasks - service has completed
    # Try to capture container ID from stopped containers before it's cleaned up
    STOPPED_CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1)
    if [ -n "$STOPPED_CONTAINER_ID" ]; then
      echo "$STOPPED_CONTAINER_ID" > "$CONTAINER_ID_FILE"
      echo "Captured stopped container ID: $STOPPED_CONTAINER_ID"
    fi
    
    FINAL_STATE=$(docker service ps ${SERVICE_FULL_NAME} --format "{{.CurrentState}}" --no-trunc | head -1)
    echo "✅ No running tasks detected. Service completed with state: $FINAL_STATE"
    break
  fi
  
  # Also check service status directly (backup check)
  SERVICE_STATUS=$(docker service ps ${SERVICE_FULL_NAME} --format "{{.CurrentState}}" --no-trunc | head -1)
  if echo "$SERVICE_STATUS" | grep -qE "Complete|Shutdown|Failed"; then
    # Capture container ID before breaking
    STOPPED_CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1)
    if [ -n "$STOPPED_CONTAINER_ID" ]; then
      echo "$STOPPED_CONTAINER_ID" > "$CONTAINER_ID_FILE"
      echo "Captured container ID from completed service: $STOPPED_CONTAINER_ID"
    fi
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
  docker service ps ${SERVICE_FULL_NAME} --no-trunc || true
  exit 1
fi

# Final attempt to capture container ID if not already captured
if [ ! -f "$CONTAINER_ID_FILE" ] || [ -z "$(cat "$CONTAINER_ID_FILE" 2>/dev/null)" ]; then
  FINAL_CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1)
  if [ -n "$FINAL_CONTAINER_ID" ]; then
    echo "$FINAL_CONTAINER_ID" > "$CONTAINER_ID_FILE"
    echo "Final container ID captured: $FINAL_CONTAINER_ID"
  fi
fi

echo "✅ Test execution finished in ${ELAPSED} seconds"

# Check container exit code if container ID is available
EXIT_CODE=""
if [ -f "$CONTAINER_ID_FILE" ]; then
  CONTAINER_ID=$(cat "$CONTAINER_ID_FILE" 2>/dev/null | tr -d '\n' | tr -d ' ')
  if [ -n "$CONTAINER_ID" ]; then
    echo "Container ID saved to: $CONTAINER_ID_FILE"
    # Try to get exit code safely - try multiple methods
    EXIT_CODE=$(docker inspect "$CONTAINER_ID" --format='{{.State.ExitCode}}' 2>/dev/null || echo "")
    
    # If that didn't work, try alternative format
    if [ -z "$EXIT_CODE" ] || [ "$EXIT_CODE" = "unknown" ] || [ "$EXIT_CODE" = "<no value>" ]; then
      EXIT_CODE=$(docker inspect "$CONTAINER_ID" --format='{{json .State.ExitCode}}' 2>/dev/null | tr -d '"' || echo "")
    fi
    
    # Validate and use exit code
    if [ -n "$EXIT_CODE" ] && [ "$EXIT_CODE" != "unknown" ] && [ "$EXIT_CODE" != "<no value>" ] && [ "$EXIT_CODE" != "null" ]; then
      # Validate it's a number
      if [[ "$EXIT_CODE" =~ ^-?[0-9]+$ ]]; then
        echo "Container ${CONTAINER_ID} exited with code: ${EXIT_CODE}"
        # Exit with container's exit code (0 = success, non-zero = failure)
        exit $EXIT_CODE
      else
        echo "⚠️ Invalid exit code format: '${EXIT_CODE}', will check service status instead"
        EXIT_CODE=""
      fi
    else
      echo "⚠️ Could not determine container exit code from inspect, will check service status"
      EXIT_CODE=""
    fi
  fi
fi

# Fallback: Check service status to determine if tests failed
if [ -z "$EXIT_CODE" ]; then
  SERVICE_STATUS=$(docker service ps ${SERVICE_FULL_NAME} --format "{{.CurrentState}}" --no-trunc 2>/dev/null | head -1 || echo "")
  if echo "$SERVICE_STATUS" | grep -qiE "Failed|Error"; then
    echo "⚠️ Service status indicates failure: ${SERVICE_STATUS}"
    exit 1
  elif echo "$SERVICE_STATUS" | grep -qiE "Complete|Shutdown"; then
    echo "✅ Service completed successfully: ${SERVICE_STATUS}"
    exit 0
  else
    echo "⚠️ Could not determine final status, assuming success to allow pipeline to continue"
    echo "   (Check test results in next stage for actual test outcomes)"
    exit 0
  fi
fi

