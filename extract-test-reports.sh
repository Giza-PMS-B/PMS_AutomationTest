# Script to wait for test execution to complete in standalone Docker Compose
# Usage: wait-for-test-execution-standalone.sh <CONTAINER_NAME>

CONTAINER_NAME=${1:-pms-automation-test}

echo "Waiting for test execution to complete..."
MAX_WAIT=600  # 10 minutes max wait
ELAPSED=0
SLEEP_INTERVAL=5

while [ $ELAPSED -lt $MAX_WAIT ]; do
  # Check if container is still running
  if ! docker ps --format "{{.Names}}" | grep -q "^${CONTAINER_NAME}$"; then
    # Container has stopped
    EXIT_CODE=$(docker inspect ${CONTAINER_NAME} --format '{{.State.ExitCode}}' 2>/dev/null || echo "unknown")
    echo "✅ Container ${CONTAINER_NAME} has stopped with exit code: ${EXIT_CODE}"
    exit $EXIT_CODE
  fi

  # Show progress every 30 seconds
  if [ $((ELAPSED % 30)) -eq 0 ]; then
    echo "Test still running... (${ELAPSED}s elapsed)"
  fi

  sleep $SLEEP_INTERVAL
  ELAPSED=$((ELAPSED + SLEEP_INTERVAL))
done

echo "⚠️ Test execution timeout after ${MAX_WAIT} seconds"
docker ps -a --filter "name=${CONTAINER_NAME}" --format "table {{.Names}}\t{{.Status}}\t{{.State}}"
exit 1
"wait-for-test-execution.sh" 33L, 1092B  
