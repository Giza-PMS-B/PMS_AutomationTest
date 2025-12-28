#!/bin/bash

# Script to extract test reports from Docker Swarm container
# Usage: extract-test-reports.sh <STACK_NAME> <SERVICE_NAME>

STACK_NAME=${1:-pms-automation}
SERVICE_NAME=${2:-pms-automation-test}

# Create reports directory
mkdir -p test-reports

# Find the container that ran the tests
CONTAINER_ID=$(docker ps -a --filter "name=${STACK_NAME}_${SERVICE_NAME}" --format "{{.ID}}" | head -1)

if [ -n "$CONTAINER_ID" ]; then
  echo "Found container: $CONTAINER_ID"
  echo "Extracting test reports..."
  
  # Copy Allure results
  docker cp ${CONTAINER_ID}:/app/reports/allure-results ./test-reports/ 2>/dev/null || \
  docker cp ${CONTAINER_ID}:/app/target/allure-results ./test-reports/ 2>/dev/null || \
  echo "⚠️ Could not find allure-results"
  
  # Copy Allure report (if generated)
  docker cp ${CONTAINER_ID}:/app/reports/allure-report ./test-reports/ 2>/dev/null || \
  docker cp ${CONTAINER_ID}:/app/target/allure-report ./test-reports/ 2>/dev/null || \
  echo "⚠️ Allure report not found (may need to generate with: mvn allure:report)"
  
  # Copy Maven surefire reports
  docker cp ${CONTAINER_ID}:/app/target/surefire-reports ./test-reports/ 2>/dev/null || \
  echo "⚠️ Could not find surefire-reports"
  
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
  echo "⚠️ Container not found. Reports may be in Docker volumes."
  echo "Use: docker volume inspect ${STACK_NAME}_test-results"
fi


