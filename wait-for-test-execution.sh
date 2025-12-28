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

while [ $ELAPSED -lt $MAX_WAIT ]; do
  # Check if service has any running tasks
  # With restart_policy: none, when container exits, there should be no running tasks
  RUNNING_TASKS=$(docker service ps ${STACK_NAME}_${SERVICE_NAME} --filter "desired-state=running" --format "{{.CurrentState}}" | grep -c "Running" || echo "0")
  
  if [ "$RUNNING_TASKS" -eq "0" ]; then
    # No running tasks - service has completed
    FINAL_STATE=$(docker service ps ${STACK_NAME}_${SERVICE_NAME} --format "{{.CurrentState}}" --no-trunc | head -1)
    echo "✅ No running tasks detected. Service completed with state: $FINAL_STATE"
    break
  fi
  
  # Also check service status directly (backup check)
  SERVICE_STATUS=$(docker service ps ${STACK_NAME}_${SERVICE_NAME} --format "{{.CurrentState}}" --no-trunc | head -1)
  if echo "$SERVICE_STATUS" | grep -qE "Complete|Shutdown|Failed"; then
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
  docker service ps ${STACK_NAME}_${SERVICE_NAME} --no-trunc || true
  exit 1
fi

echo "✅ Test execution finished in ${ELAPSED} seconds"


