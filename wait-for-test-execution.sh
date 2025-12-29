#!/bin/bash

# Script to wait for test execution to complete in Docker Swarm
# Usage: wait-for-test-execution.sh <STACK_NAME> <SERVICE_NAME>

STACK_NAME=${1:-pms-automation}
SERVICE_NAME=${2:-pms-automation-test}

echo "Waiting for test execution to complete..."
MAX_WAIT=1800  # 30 minutes max wait (for limited resources)
EXPECTED_TIME=600  # 10 minutes expected (adjusted for limited resources)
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
  # Check actual container status (more reliable than service task state)
  CURRENT_CONTAINER_ID=$(docker ps --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1)
  
  # If container is running, capture its ID
  if [ -n "$CURRENT_CONTAINER_ID" ]; then
    echo "$CURRENT_CONTAINER_ID" > "$CONTAINER_ID_FILE"
    # Container is still running, continue waiting
  else
    # No running container found - check if container has exited
    STOPPED_CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1)
    if [ -n "$STOPPED_CONTAINER_ID" ]; then
      # Container exists but is not running - it has exited
      echo "$STOPPED_CONTAINER_ID" > "$CONTAINER_ID_FILE"
      echo "✅ Container has exited: $STOPPED_CONTAINER_ID"
      break
    fi
    
    # Check service task states as fallback
    RUNNING_TASKS=$(docker service ps ${SERVICE_FULL_NAME} --filter "desired-state=running" --format "{{.CurrentState}}" | grep -cE "^Running" || echo "0")
    SERVICE_STATUS=$(docker service ps ${SERVICE_FULL_NAME} --format "{{.CurrentState}}" --no-trunc | head -1)
    
    # If no running tasks and service shows completion states, we're done
    if [ "$RUNNING_TASKS" -eq "0" ] || echo "$SERVICE_STATUS" | grep -qE "Complete|Shutdown|Failed"; then
      if [ -n "$STOPPED_CONTAINER_ID" ]; then
        echo "$STOPPED_CONTAINER_ID" > "$CONTAINER_ID_FILE"
      fi
      echo "✅ Service completed. Status: ${SERVICE_STATUS:-No running tasks}"
      break
    fi
  fi
  
  # Show progress every 30 seconds
  if [ $((ELAPSED % 30)) -eq 0 ]; then
    RUNNING_TASKS=$(docker service ps ${SERVICE_FULL_NAME} --filter "desired-state=running" --format "{{.CurrentState}}" | grep -cE "^Running" || echo "0")
    if [ -n "$CURRENT_CONTAINER_ID" ]; then
      echo "Test still running... (${ELAPSED}s elapsed, expected ~${EXPECTED_TIME}s, container: ${CURRENT_CONTAINER_ID:0:12}...)"
    else
      echo "Test still running... (${ELAPSED}s elapsed, expected ~${EXPECTED_TIME}s, running tasks: ${RUNNING_TASKS})"
    fi
  fi
  
  sleep $SLEEP_INTERVAL
  ELAPSED=$((ELAPSED + SLEEP_INTERVAL))
done

if [ $ELAPSED -ge $MAX_WAIT ]; then
  echo "⚠️ Test execution timeout after ${MAX_WAIT} seconds"
  echo "Checking final service status..."
  docker service ps ${SERVICE_FULL_NAME} --no-trunc || true
  
  # Try to find container even after timeout
  FINAL_CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1)
  if [ -n "$FINAL_CONTAINER_ID" ]; then
    echo "$FINAL_CONTAINER_ID" > "$CONTAINER_ID_FILE"
    echo "Found container after timeout: $FINAL_CONTAINER_ID"
    # Check if container has actually exited
    CONTAINER_STATUS=$(docker inspect "$FINAL_CONTAINER_ID" --format='{{.State.Status}}' 2>/dev/null || echo "")
    if [ "$CONTAINER_STATUS" = "exited" ]; then
      echo "⚠️ Container has exited but script timed out - this may indicate a detection issue"
      # Don't exit 1 here - let the exit code checking logic handle it
    else
      echo "⚠️ Container still running after timeout - tests may be stuck"
      exit 1
    fi
  else
    echo "⚠️ No container found after timeout"
    exit 1
  fi
fi

# Final attempt to capture container ID if not already captured
if [ ! -f "$CONTAINER_ID_FILE" ] || [ -z "$(cat "$CONTAINER_ID_FILE" 2>/dev/null | tr -d ' \n\r\t')" ]; then
  FINAL_CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1 | tr -d ' \n\r\t')
  if [ -n "$FINAL_CONTAINER_ID" ] && [ ${#FINAL_CONTAINER_ID} -ge 12 ]; then
    echo "$FINAL_CONTAINER_ID" > "$CONTAINER_ID_FILE"
    echo "Final container ID captured: $FINAL_CONTAINER_ID"
  fi
fi

echo "✅ Test execution finished in ${ELAPSED} seconds"

# Check container exit code if container ID is available
EXIT_CODE=""
CONTAINER_ID=""
if [ -f "$CONTAINER_ID_FILE" ]; then
  # Read container ID and clean it up
  CONTAINER_ID=$(cat "$CONTAINER_ID_FILE" 2>/dev/null | head -1 | sed 's/[^a-f0-9]//g' | grep -E '^[a-f0-9]{12,64}$' || echo "")
  
  # If still empty, try to get it from Docker directly
  if [ -z "$CONTAINER_ID" ]; then
    CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1 | tr -d ' \n\r\t')
    if [ -n "$CONTAINER_ID" ] && [ ${#CONTAINER_ID} -ge 12 ]; then
      echo "$CONTAINER_ID" > "$CONTAINER_ID_FILE"
    fi
  fi
  
  if [ -n "$CONTAINER_ID" ] && [ ${#CONTAINER_ID} -ge 12 ]; then
    echo "Container ID: ${CONTAINER_ID} (saved to: $CONTAINER_ID_FILE)"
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
        if [ "$EXIT_CODE" -eq 0 ]; then
          echo "✅ Tests completed successfully"
        else
          echo "⚠️ Tests completed with failures (exit code: ${EXIT_CODE})"
        fi
        echo "Proceeding to next stage to check test results..."
        # Always exit 0 to proceed to next stage regardless of test results
        exit 0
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
    echo "Proceeding to next stage to check test results..."
    exit 0
  elif echo "$SERVICE_STATUS" | grep -qiE "Complete|Shutdown"; then
    echo "✅ Service completed: ${SERVICE_STATUS}"
    echo "Proceeding to next stage to check test results..."
    exit 0
  else
    echo "⚠️ Could not determine final status, proceeding to next stage"
    echo "   (Check test results in next stage for actual test outcomes)"
    exit 0
  fi
fi

