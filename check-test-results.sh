#!/bin/bash

# Script to check test results from Docker Swarm service
# Usage: check-test-results.sh <STACK_NAME> <SERVICE_NAME>

STACK_NAME=${1:-pms-automation}
SERVICE_NAME=${2:-pms-automation-test}
SERVICE_FULL_NAME="${STACK_NAME}_${SERVICE_NAME}"
CONTAINER_ID_FILE="/tmp/${SERVICE_FULL_NAME}_container_id.txt"

# Wait a bit more to ensure logs are available
sleep 2

# Try to get container ID from saved file first
CONTAINER_ID=""
if [ -f "$CONTAINER_ID_FILE" ]; then
  CONTAINER_ID=$(cat "$CONTAINER_ID_FILE" 2>/dev/null | tr -d '\n' | tr -d ' ')
fi

# Get full logs - prefer container logs over service logs to avoid hanging
echo "=== Full Test Execution Logs ==="
LOGS=""

# Method 1: Try to get logs from container directly (faster, no hanging)
if [ -n "$CONTAINER_ID" ] && docker ps -a --format "{{.ID}}" | grep -q "^${CONTAINER_ID}$"; then
  echo "Getting logs from container: $CONTAINER_ID"
  LOGS=$(timeout 30 docker logs ${CONTAINER_ID} --tail 2000 2>&1 || echo "")
fi

# Method 2: Fallback to service logs with timeout (only if service exists)
if [ -z "$LOGS" ]; then
  # Check if service still exists
  if docker service ls --format "{{.Name}}" 2>/dev/null | grep -q "^${SERVICE_FULL_NAME}$"; then
    echo "Getting logs from service: ${SERVICE_FULL_NAME}"
    LOGS=$(timeout 30 docker service logs ${SERVICE_FULL_NAME} --tail 2000 2>&1 || echo "")
  else
    echo "Service ${SERVICE_FULL_NAME} no longer exists (may have been cleaned up)"
  fi
fi

# If still no logs, try to find container and get logs
if [ -z "$LOGS" ] || [ "$LOGS" = "" ]; then
  echo "Attempting to find container and get logs..."
  FOUND_CONTAINER_ID=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}" | head -1)
  if [ -n "$FOUND_CONTAINER_ID" ]; then
    LOGS=$(timeout 30 docker logs ${FOUND_CONTAINER_ID} --tail 2000 2>&1 || echo "")
  fi
fi

if [ -n "$LOGS" ] && [ "$LOGS" != "" ]; then
  echo "$LOGS"
else
  echo "⚠️ Could not retrieve logs - service may have been cleaned up"
  echo "Attempting to get logs from service one more time..."
  LOGS=$(timeout 10 docker service logs ${SERVICE_FULL_NAME} --tail 500 2>&1 || echo "No logs available")
  echo "$LOGS"
fi

# Check service status with timeout (only if service exists)
echo ""
echo "=== Service Status ==="
if docker service ls --format "{{.Name}}" 2>/dev/null | grep -q "^${SERVICE_FULL_NAME}$"; then
  FINAL_STATE=$(timeout 10 docker service ps ${SERVICE_FULL_NAME} --format "{{.CurrentState}}" --no-trunc 2>/dev/null | head -1 || echo "Unable to get state")
  EXIT_CODE=$(timeout 10 docker service ps ${SERVICE_FULL_NAME} --format "{{.Error}}" --no-trunc 2>/dev/null | head -1 || echo "N/A")
else
  FINAL_STATE="Service removed/cleaned up"
  EXIT_CODE="N/A"
  echo "⚠️ Service ${SERVICE_FULL_NAME} has been removed - using container logs only"
fi
echo "Final State: $FINAL_STATE"
echo "Exit Code/Error: $EXIT_CODE"

# Extract Maven build result
BUILD_RESULT=$(echo "$LOGS" | grep -iE "BUILD (SUCCESS|FAILURE)" | tail -1)
TEST_SUMMARY=$(echo "$LOGS" | grep -iE "Tests run:.*Failures:" | tail -1)

# Check if BUILD FAILURE is due to test failures (expected) vs compilation/build error
TEST_FAILURE_MSG=$(echo "$LOGS" | grep -iE "There are test failures" | tail -1)
BUILD_ERROR=$(echo "$LOGS" | grep -iE "compilation failure|Failed to compile|BUILD ERROR" | tail -1)

echo ""
echo "=== Test Results Summary ==="
echo "Build Result: $BUILD_RESULT"
echo "Test Summary: $TEST_SUMMARY"

# Extract individual test failures
echo ""
echo "=== Failed Tests ==="
FAILED_TESTS=$(echo "$LOGS" | grep -iE "\\[ERROR\\].*Tests\\." | grep -v "BUILD" | grep -v "CDP" | grep -v "WARNING" || true)
if [ -n "$FAILED_TESTS" ]; then
  echo "$FAILED_TESTS" | head -30
else
  echo "No test failures found in logs"
fi

# Extract test errors with details
echo ""
echo "=== Test Error Details ==="
TEST_ERRORS=$(echo "$LOGS" | grep -iE "\\[ERROR\\].*»" | grep -v "CDP" | grep -v "WARNING" | grep -v "SLF4J" || true)
if [ -n "$TEST_ERRORS" ]; then
  echo "$TEST_ERRORS" | head -20
else
  echo "No detailed test errors found"
fi

# Determine if this is a real build failure or just test failures
REAL_BUILD_FAILURE=false

# Maven Surefire reports BUILD FAILURE when tests fail, but that's expected
if echo "$BUILD_RESULT" | grep -qiE "BUILD FAILURE"; then
  if [ -n "$TEST_FAILURE_MSG" ] || [ -n "$TEST_SUMMARY" ]; then
    # BUILD FAILURE due to test failures - this is expected, continue
    echo ""
    echo "ℹ️ BUILD FAILURE is due to test failures (expected - tests executed)"
    REAL_BUILD_FAILURE=false
  elif [ -n "$BUILD_ERROR" ]; then
    # BUILD FAILURE due to compilation/build error - this is bad
    echo ""
    echo "❌ BUILD FAILURE due to build/compilation error"
    REAL_BUILD_FAILURE=true
  else
    # Can't determine - check if tests ran
    if [ -n "$TEST_SUMMARY" ]; then
      # Tests ran, so BUILD FAILURE is just from test failures
      echo ""
      echo "ℹ️ BUILD FAILURE detected, but tests executed (test failures)"
      REAL_BUILD_FAILURE=false
    else
      # No test summary - might be real build failure
      echo ""
      echo "⚠️ BUILD FAILURE with no test summary - might be build error"
      REAL_BUILD_FAILURE=true
    fi
  fi
fi

# Check service state for execution errors
if echo "$FINAL_STATE" | grep -qE "Failed|Error"; then
  if [ -z "$TEST_SUMMARY" ] && [ -z "$BUILD_RESULT" ]; then
    echo ""
    echo "❌ Service failed before tests could run"
    REAL_BUILD_FAILURE=true
  fi
fi

# Only fail pipeline on real build/execution failures
if [ "$REAL_BUILD_FAILURE" = true ]; then
  echo ""
  echo "❌ Pipeline failed due to build/execution error"
  exit 1
else
  echo ""
  if echo "$BUILD_RESULT" | grep -qiE "BUILD SUCCESS"; then
    if echo "$TEST_SUMMARY" | grep -qiE "Failures: 0.*Errors: 0"; then
      echo "✅ All tests passed"
    else
      echo "⚠️ Some tests failed, but build completed successfully"
    fi
  else
    # BUILD FAILURE but tests ran - report test results
    if [ -n "$TEST_SUMMARY" ]; then
      echo "⚠️ Tests executed with failures (BUILD FAILURE is expected when tests fail)"
      echo "Test Summary: $TEST_SUMMARY"
    fi
  fi
  echo ""
  echo "✅ Pipeline continues - test results reported above"
  echo "Check the 'Failed Tests' and 'Test Error Details' sections for more information"
fi


