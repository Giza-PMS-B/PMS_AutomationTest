#!/bin/bash

# Script to host Allure report locally
# Usage: ./host-allure-report.sh [PORT] [REPORT_DIR]

# Get script directory for absolute paths
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

PORT=${1:-8089}
REPORT_DIR=${2:-""}

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo "═══════════════════════════════════════════════════════════════"
echo "🌐 ALLURE REPORT HOSTING"
echo "═══════════════════════════════════════════════════════════════"
echo ""

# Try to find Allure report directory
ALLURE_REPORT_DIR=""

# Method 1: Use provided directory (convert to absolute if relative)
if [ -n "$REPORT_DIR" ]; then
  # Convert to absolute path if relative
  if [[ "$REPORT_DIR" != /* ]]; then
    REPORT_DIR="$(cd "$REPORT_DIR" 2>/dev/null && pwd || echo "$REPORT_DIR")"
  fi
  if [ -d "$REPORT_DIR" ] && [ -f "$REPORT_DIR/index.html" ]; then
    ALLURE_REPORT_DIR="$REPORT_DIR"
    echo "✅ Using provided directory: $REPORT_DIR"
  elif [ -d "$REPORT_DIR" ]; then
    echo "⚠️  Directory provided but index.html not found: $REPORT_DIR"
  fi
fi

# Method 2: Check test-reports directory (from pipeline)
if [ -z "$ALLURE_REPORT_DIR" ]; then
  TEST_REPORTS_DIR="${SCRIPT_DIR}/test-reports/allure-report"
  if [ -d "$TEST_REPORTS_DIR" ] && [ -f "$TEST_REPORTS_DIR/index.html" ]; then
    ALLURE_REPORT_DIR="$TEST_REPORTS_DIR"
    echo "✅ Found report in: $TEST_REPORTS_DIR"
  else
    TEST_REPORTS_ALT="${SCRIPT_DIR}/test-reports"
    if [ -d "$TEST_REPORTS_ALT" ] && [ -f "$TEST_REPORTS_ALT/index.html" ]; then
      ALLURE_REPORT_DIR="$TEST_REPORTS_ALT"
      echo "✅ Found report in: $TEST_REPORTS_ALT"
    fi
  fi
fi

# Method 3: Check manual-results directory
if [ -z "$ALLURE_REPORT_DIR" ]; then
  MANUAL_RESULTS_DIR="${SCRIPT_DIR}/manual-results/allure-report"
  if [ -d "$MANUAL_RESULTS_DIR" ] && [ -f "$MANUAL_RESULTS_DIR/index.html" ]; then
    ALLURE_REPORT_DIR="$MANUAL_RESULTS_DIR"
    echo "✅ Found report in: $MANUAL_RESULTS_DIR"
  else
    MANUAL_RESULTS_ALT="${SCRIPT_DIR}/manual-results"
    if [ -d "$MANUAL_RESULTS_ALT" ] && [ -f "$MANUAL_RESULTS_ALT/index.html" ]; then
      ALLURE_REPORT_DIR="$MANUAL_RESULTS_ALT"
      echo "✅ Found report in: $MANUAL_RESULTS_ALT"
    fi
  fi
fi

# Method 4: Check target directory (if running from project root)
if [ -z "$ALLURE_REPORT_DIR" ]; then
  TARGET_DIR="${SCRIPT_DIR}/target/allure-report"
  if [ -d "$TARGET_DIR" ] && [ -f "$TARGET_DIR/index.html" ]; then
    ALLURE_REPORT_DIR="$TARGET_DIR"
    echo "✅ Found report in: $TARGET_DIR"
  fi
fi

# Check if report directory was found
if [ -z "$ALLURE_REPORT_DIR" ]; then
  echo ""
  echo -e "${RED}❌ Allure report not found!${NC}"
  echo ""
  echo "Searched in:"
  echo "  - ${SCRIPT_DIR}/test-reports/allure-report"
  echo "  - ${SCRIPT_DIR}/test-reports"
  echo "  - ${SCRIPT_DIR}/manual-results/allure-report"
  echo "  - ${SCRIPT_DIR}/manual-results"
  echo "  - ${SCRIPT_DIR}/target/allure-report"
  echo ""
  echo "Usage:"
  echo "  ./host-allure-report.sh [PORT] [REPORT_DIR]"
  echo ""
  echo "Examples:"
  echo "  ./host-allure-report.sh"
  echo "  ./host-allure-report.sh 8089"
  echo "  ./host-allure-report.sh 8089 ${SCRIPT_DIR}/test-reports/allure-report"
  echo ""
  exit 1
fi

# Ensure absolute path
if [[ "$ALLURE_REPORT_DIR" != /* ]]; then
  ALLURE_REPORT_DIR="$(cd "$ALLURE_REPORT_DIR" && pwd)"
fi

# Check if port is available
if command -v lsof >/dev/null 2>&1; then
  if lsof -Pi :$PORT -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo -e "${YELLOW}⚠️  Port $PORT is already in use${NC}"
    echo "Please choose a different port or stop the process using port $PORT"
    echo ""
    echo "To find process using port $PORT:"
    echo "  lsof -i :$PORT"
    exit 1
  fi
fi

echo ""
echo "Report directory: $ALLURE_REPORT_DIR"
echo "Port: $PORT"
echo ""

# Check Python version
PYTHON_CMD=""
if command -v python3 >/dev/null 2>&1; then
  PYTHON_CMD="python3"
elif command -v python >/dev/null 2>&1; then
  PYTHON_VERSION=$(python --version 2>&1 | grep -oE '[0-9]+\.[0-9]+' | head -1)
  if [ "$(echo "$PYTHON_VERSION >= 3.0" | bc 2>/dev/null)" = "1" ] || [ -z "$PYTHON_VERSION" ]; then
    PYTHON_CMD="python"
  fi
fi

if [ -z "$PYTHON_CMD" ]; then
  echo -e "${RED}❌ Python 3 not found!${NC}"
  echo "Please install Python 3 to host the report"
  exit 1
fi

echo "═══════════════════════════════════════════════════════════════"
echo -e "${GREEN}🚀 Starting Allure report server...${NC}"
echo "═══════════════════════════════════════════════════════════════"
echo ""
echo "Report URL:"
echo -e "${GREEN}  http://localhost:$PORT${NC}"
echo ""
echo "Press Ctrl+C to stop the server"
echo ""
echo "═══════════════════════════════════════════════════════════════"

# Change to report directory and start server
cd "$ALLURE_REPORT_DIR"

# Start HTTP server
$PYTHON_CMD -m http.server $PORT 2>&1

