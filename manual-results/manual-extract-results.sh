#!/bin/bash

# Manual Test Results Extraction Script
# Use this when pipeline stops and you need to get results manually

STACK_NAME=${1:-pms-automation}
SERVICE_NAME=${2:-pms-automation-test}
SERVICE_FULL_NAME="${STACK_NAME}_${SERVICE_NAME}"

echo "═══════════════════════════════════════════════════════════════"
echo "🔍 MANUAL TEST RESULTS EXTRACTION"
echo "═══════════════════════════════════════════════════════════════"
echo ""

# 1. Find the MOST RECENT container
echo "Step 1: Finding most recent test container..."

# Try to get container ID from saved file first (most reliable - current run)
CONTAINER_ID_FILE="/tmp/${SERVICE_FULL_NAME}_container_id.txt"
if [ -f "$CONTAINER_ID_FILE" ]; then
  SAVED_CONTAINER_ID=$(cat "$CONTAINER_ID_FILE" 2>/dev/null | head -1 | tr -d '\n\r\t ' | grep -oE '^[a-f0-9]{12,64}$' || echo "")
  if [ -n "$SAVED_CONTAINER_ID" ] && docker ps -a --format "{{.ID}}" | grep -q "^${SAVED_CONTAINER_ID}$"; then
    CONTAINER_ID="$SAVED_CONTAINER_ID"
    echo "✅ Using saved container ID from current run: $CONTAINER_ID"
  elif [ -n "$SAVED_CONTAINER_ID" ]; then
    echo "⚠️  Saved container ID ($SAVED_CONTAINER_ID) not found, will find most recent container"
  else
    echo "ℹ️  Saved container ID file exists but is empty/invalid, will find most recent container"
  fi
fi

# If no saved ID, get most recent container sorted by creation time
if [ -z "$CONTAINER_ID" ]; then
  echo "Finding most recent container by creation time..."
  # Get all containers with the service name, sort by creation time (newest first)
  CONTAINER_LIST=$(docker ps -a --filter "name=${SERVICE_FULL_NAME}" --format "{{.ID}}|{{.CreatedAt}}|{{.Status}}" 2>/dev/null)
  
  if [ -n "$CONTAINER_LIST" ]; then
    CONTAINER_ID=$(echo "$CONTAINER_LIST" | sort -t'|' -k2 -r | head -1 | cut -d'|' -f1)
    echo "Found $(echo "$CONTAINER_LIST" | wc -l) container(s) with name ${SERVICE_FULL_NAME}"
  fi
fi

if [ -z "$CONTAINER_ID" ]; then
  echo "❌ No container found with name: ${SERVICE_FULL_NAME}"
  echo ""
  echo "Available containers:"
  docker ps -a --filter "name=${STACK_NAME}" --format "table {{.ID}}\t{{.Status}}\t{{.Names}}\t{{.CreatedAt}}" 2>/dev/null || echo "No containers found"
  exit 1
fi

# Show container details for verification
CONTAINER_CREATED=$(docker inspect $CONTAINER_ID --format='{{.Created}}' 2>/dev/null || echo "unknown")
CONTAINER_STATUS=$(docker inspect $CONTAINER_ID --format='{{.State.Status}}' 2>/dev/null || echo "unknown")
EXIT_CODE=$(docker inspect $CONTAINER_ID --format='{{.State.ExitCode}}' 2>/dev/null || echo "unknown")

echo "✅ Found container: $CONTAINER_ID"
echo "   Created: $CONTAINER_CREATED"
echo "   Status: $CONTAINER_STATUS"
echo "   Exit Code: $EXIT_CODE"

if [ "$CONTAINER_STATUS" = "exited" ]; then
  echo "   ℹ️  Container has exited - can still read logs and copy files"
fi
echo ""

# 2. Check container status
echo "Step 2: Checking container status..."
CONTAINER_STATUS=$(docker inspect $CONTAINER_ID --format='{{.State.Status}}' 2>/dev/null || echo "unknown")
EXIT_CODE=$(docker inspect $CONTAINER_ID --format='{{.State.ExitCode}}' 2>/dev/null || echo "unknown")
echo "Status: $CONTAINER_STATUS"
echo "Exit Code: $EXIT_CODE"

if [ "$CONTAINER_STATUS" = "exited" ] || [ "$CONTAINER_STATUS" = "dead" ]; then
  echo "ℹ️  Container is stopped - this is OK, we can still read logs and copy files"
elif [ "$CONTAINER_STATUS" = "running" ]; then
  echo "ℹ️  Container is still running"
else
  echo "⚠️  Container status: $CONTAINER_STATUS"
fi
echo ""

# 3. Get logs (works on both running AND stopped containers)
echo "Step 3: Extracting test logs..."
mkdir -p manual-results
if docker logs $CONTAINER_ID --tail 1000 > manual-results/test-logs.txt 2>&1; then
  echo "✅ Logs saved to: manual-results/test-logs.txt"
  echo "   (Docker logs work on stopped containers - logs are stored by Docker's logging driver)"
else
  echo "❌ Failed to read logs - container may have been removed"
fi
echo ""

# 4. Extract reports (from paths defined in Dockerfile)
echo "Step 4: Extracting test reports..."
echo "Attempting to copy reports from container..."

# Copy merged allure-results (EN + AR combined) - priority location
echo "Copying merged allure-results (EN + AR combined)..."
timeout 30 docker cp $CONTAINER_ID:/app/reports/allure-results ./manual-results/ 2>/dev/null && \
  echo "✅ Copied merged allure-results" || \
  (timeout 30 docker cp $CONTAINER_ID:/app/target/allure-results ./manual-results/target-allure-results 2>/dev/null && \
   echo "✅ Copied allure-results from target" || \
   echo "⚠️ Could not copy allure-results")

# Copy Allure report
echo "Copying Allure report..."
timeout 30 docker cp $CONTAINER_ID:/app/reports/allure-report ./manual-results/ 2>/dev/null && \
  echo "✅ Copied allure-report" || \
  (timeout 30 docker cp $CONTAINER_ID:/app/target/allure-report ./manual-results/target-allure-report 2>/dev/null && \
   echo "✅ Copied allure-report from target" || \
   echo "⚠️ Could not copy allure-report")

# Copy EN test results (separate)
echo "Copying EN test results..."
timeout 30 docker cp $CONTAINER_ID:/app/reports/en-results ./manual-results/en-results 2>/dev/null && \
  echo "✅ Copied en-results" || echo "⚠️ Could not copy en-results"

# Copy AR test results (separate)
echo "Copying AR test results..."
timeout 30 docker cp $CONTAINER_ID:/app/reports/ar-results ./manual-results/ar-results 2>/dev/null && \
  echo "✅ Copied ar-results" || echo "⚠️ Could not copy ar-results"

# Copy Maven surefire reports
echo "Copying Maven surefire reports..."
timeout 30 docker cp $CONTAINER_ID:/app/target/surefire-reports ./manual-results/ 2>/dev/null && \
  echo "✅ Copied surefire-reports" || echo "⚠️ Could not copy surefire-reports"

echo ""

# 5. Check Docker volumes (alternative method)
echo "Step 5: Checking Docker volumes..."
VOLUME_TEST_RESULTS="${STACK_NAME}_test-results"
VOLUME_TEST_REPORTS="${STACK_NAME}_test-reports"

if docker volume ls --format "{{.Name}}" | grep -q "^${VOLUME_TEST_RESULTS}$"; then
  echo "Found volume: ${VOLUME_TEST_RESULTS}"
  docker run --rm \
    -v "${VOLUME_TEST_RESULTS}:/source" \
    -v "$(pwd)/manual-results:/dest" \
    alpine sh -c "cp -r /source/* /dest/volume-results/ 2>/dev/null || true" 2>/dev/null && \
    echo "✅ Extracted from volume: ${VOLUME_TEST_RESULTS}" || \
    echo "⚠️ Could not extract from volume"
fi

if docker volume ls --format "{{.Name}}" | grep -q "^${VOLUME_TEST_REPORTS}$"; then
  echo "Found volume: ${VOLUME_TEST_REPORTS}"
  docker run --rm \
    -v "${VOLUME_TEST_REPORTS}:/source" \
    -v "$(pwd)/manual-results:/dest" \
    alpine sh -c "cp -r /source/* /dest/volume-reports/ 2>/dev/null || true" 2>/dev/null && \
    echo "✅ Extracted from volume: ${VOLUME_TEST_REPORTS}" || \
    echo "⚠️ Could not extract from volume"
fi

echo ""
echo "═══════════════════════════════════════════════════════════════"
echo "📁 EXTRACTED RESULTS SUMMARY"
echo "═══════════════════════════════════════════════════════════════"
echo ""
echo "Location: $(pwd)/manual-results/"
echo ""
if [ -d "./manual-results" ] && [ "$(ls -A ./manual-results 2>/dev/null)" ]; then
  echo "Contents:"
  ls -lah ./manual-results/
  echo ""
  echo "To view logs:"
  echo "  cat manual-results/test-logs.txt"
  echo ""
  echo "To view Allure report (if available):"
  echo "  cd manual-results/allure-report && python3 -m http.server 8089"
  echo "  Then open: http://localhost:8089"
  
  # Check if reports were actually extracted
  echo ""
  echo "Report verification:"
  if [ -d "./manual-results/allure-results" ] && [ "$(ls -A ./manual-results/allure-results 2>/dev/null)" ]; then
    echo "  ✅ Allure results found: $(ls -1 ./manual-results/allure-results | wc -l) files"
  else
    echo "  ⚠️  No allure-results found"
  fi
  
  if [ -d "./manual-results/allure-report" ] && [ -f "./manual-results/allure-report/index.html" ]; then
    echo "  ✅ Allure report found (index.html exists)"
  else
    echo "  ⚠️  No allure-report found (may need to generate)"
  fi
  
  if [ -d "./manual-results/en-results" ] && [ "$(ls -A ./manual-results/en-results 2>/dev/null)" ]; then
    echo "  ✅ EN test results found"
  fi
  
  if [ -d "./manual-results/ar-results" ] && [ "$(ls -A ./manual-results/ar-results 2>/dev/null)" ]; then
    echo "  ✅ AR test results found"
  fi
else
  echo "⚠️ No results found"
fi
echo "═══════════════════════════════════════════════════════════════"

