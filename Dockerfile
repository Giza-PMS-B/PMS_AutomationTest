# Multi-stage build for Maven Test Automation Project
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

# Copy pom.xml first for dependency caching
COPY pom.xml .

# Download dependencies (cached layer)
RUN mvn dependency:go-offline -B

# Copy source code
# Note: This COPY will invalidate cache if any file in src/ changes
COPY src ./src

# Build project (compile, don't run tests yet)
# mvn clean ensures no stale compiled classes interfere
RUN mvn clean compile -B

# Runtime stage
# Using JDK instead of JRE because mvn clean test needs to compile
FROM eclipse-temurin:21-jdk-jammy

WORKDIR /app

# Install dependencies for Chrome and ChromeDriver
RUN apt-get update && \
    apt-get install -y \
    wget \
    gnupg \
    unzip \
    curl \
    xvfb \
    python3 \
    ca-certificates \
    fonts-liberation \
    libasound2 \
    libatk-bridge2.0-0 \
    libatk1.0-0 \
    libatspi2.0-0 \
    libcups2 \
    libdbus-1-3 \
    libdrm2 \
    libgbm1 \
    libgtk-3-0 \
    libnspr4 \
    libnss3 \
    libwayland-client0 \
    libxcomposite1 \
    libxdamage1 \
    libxfixes3 \
    libxkbcommon0 \
    libxrandr2 \
    xdg-utils \
    && rm -rf /var/lib/apt/lists/*

# Cache busting - change this value to force rebuild of Chrome installation
ARG CACHE_BUST=2024-01-15-v2

# Install Chrome and ChromeDriver using Chrome for Testing API
# This avoids apt repository issues and ensures matching versions
# Updated: 2024 - Using Chrome for Testing instead of apt repository
RUN echo "Cache bust: ${CACHE_BUST}" && \
    set -e && \
    # Detect architecture
    ARCH=$(dpkg --print-architecture) && \
    echo "Detected architecture: $ARCH" && \
    # Map architecture to Chrome for Testing format
    # Note: Chrome for Testing uses "linux64" for both amd64 and arm64, but downloads are architecture-specific
    if [ "$ARCH" = "amd64" ] || [ "$ARCH" = "x86_64" ]; then \
        CHROME_ARCH="linux64"; \
        CHROME_PLATFORM="linux64"; \
    elif [ "$ARCH" = "arm64" ] || [ "$ARCH" = "aarch64" ]; then \
        # Chrome for Testing ARM64 support - check if available, otherwise use amd64 (may work via emulation)
        CHROME_ARCH="linux64"; \
        CHROME_PLATFORM="linux64"; \
        echo "Warning: Building on ARM64. Chrome for Testing may have limited ARM64 support."; \
    else \
        echo "Unsupported architecture: $ARCH. Only amd64/x86_64 and arm64/aarch64 are supported." && exit 1; \
    fi && \
    # Get Chrome stable version from API
    CHROME_VERSION=$(curl -sf "https://googlechromelabs.github.io/chrome-for-testing/last-known-good-versions-with-downloads.json" 2>/dev/null | python3 -c "import sys, json; data=json.load(sys.stdin); print(data['channels']['Stable']['version'])" 2>/dev/null || echo "") && \
    if [ -z "$CHROME_VERSION" ]; then \
        # Fallback: try grep method
        CHROME_VERSION=$(curl -sf "https://googlechromelabs.github.io/chrome-for-testing/last-known-good-versions-with-downloads.json" 2>/dev/null | grep -A 2 '"stable"' | grep '"version"' | head -1 | cut -d'"' -f4 || echo "") && \
        if [ -z "$CHROME_VERSION" ]; then \
            CHROME_VERSION="131.0.6778.85"; \
            echo "Using fallback Chrome version: $CHROME_VERSION"; \
        fi; \
    fi && \
    echo "Installing Chrome version: $CHROME_VERSION" && \
    # Install Chrome
    echo "Downloading Chrome ${CHROME_PLATFORM} version ${CHROME_VERSION}..." && \
    wget -q "https://storage.googleapis.com/chrome-for-testing-public/${CHROME_VERSION}/${CHROME_PLATFORM}/chrome-${CHROME_PLATFORM}.zip" -O /tmp/chrome.zip && \
    unzip -q /tmp/chrome.zip -d /opt/ && \
    mv /opt/chrome-${CHROME_PLATFORM} /opt/chrome && \
    ln -sf /opt/chrome/chrome /usr/local/bin/google-chrome && \
    chmod +x /usr/local/bin/google-chrome && \
    rm -f /tmp/chrome.zip && \
    # Install ChromeDriver (matching Chrome version)
    echo "Downloading ChromeDriver ${CHROME_PLATFORM} version ${CHROME_VERSION}..." && \
    wget -q "https://storage.googleapis.com/chrome-for-testing-public/${CHROME_VERSION}/${CHROME_PLATFORM}/chromedriver-${CHROME_PLATFORM}.zip" -O /tmp/chromedriver.zip && \
    unzip -q /tmp/chromedriver.zip -d /tmp/ && \
    mv /tmp/chromedriver-${CHROME_PLATFORM}/chromedriver /usr/local/bin/chromedriver && \
    chmod +x /usr/local/bin/chromedriver && \
    rm -rf /tmp/chromedriver.zip /tmp/chromedriver-${CHROME_PLATFORM} && \
    # Verify installations
    echo "Verifying installations..." && \
    google-chrome --version && \
    chromedriver --version && \
    echo "Chrome and ChromeDriver installed successfully"

# Set ChromeDriver path
ENV PATH="/usr/local/bin:${PATH}"
ENV CHROME_BIN=/usr/local/bin/google-chrome
ENV CHROMEDRIVER_PATH=/usr/local/bin/chromedriver

# Install Maven
RUN apt-get update && \
    apt-get install -y maven && \
    rm -rf /var/lib/apt/lists/*

# Copy built artifacts from builder stage
COPY --from=builder /app/target ./target
COPY --from=builder /app/src ./src
COPY --from=builder /app/pom.xml .

# Set working directory
WORKDIR /app

# Run tests with Maven, using environment variables for configuration
# baseUrl defaults to value in enviroment.properties if not provided via environment variable
# Run tests twice: once with language=EN and once with Language=AR
# Copy results to volume mounts after tests complete (even if tests fail)
CMD echo "=== Running tests with language=EN ===" && \
    mvn clean test -B \
    -Dbrowser=${browser:-chrome} \
    -Dheadless=${headless:-true} \
    -DwindowMaximize=${windowMaximize:-true} \
    `[ -n "$windowSize" ] && echo "-DwindowSize=$windowSize"` \
    `[ -n "$baseUrl" ] && echo "-DbaseUrl=$baseUrl"` \
    -DwaitTimeOutSeconds=${waitTimeOutSeconds:-80} \
    -Dlanguage=EN; \
    EN_EXIT_CODE=$?; \
    echo "=== Saving EN test results ===" && \
    mkdir -p /app/reports/en-results && \
    cp -r /app/target/allure-results/* /app/reports/en-results/ 2>/dev/null || true && \
    cp -r /app/target/surefire-reports /app/reports/en-results/ 2>/dev/null || true && \
    echo "=== Running tests with Language=AR ===" && \
    mvn clean test -B \
    -Dbrowser=${browser:-chrome} \
    -Dheadless=${headless:-true} \
    -DwindowMaximize=${windowMaximize:-true} \
    `[ -n "$windowSize" ] && echo "-DwindowSize=$windowSize"` \
    `[ -n "$baseUrl" ] && echo "-DbaseUrl=$baseUrl"` \
    -DwaitTimeOutSeconds=${waitTimeOutSeconds:-80} \
    -DLanguage=AR; \
    AR_EXIT_CODE=$?; \
    echo "=== Saving AR test results ===" && \
    mkdir -p /app/reports/ar-results && \
    cp -r /app/target/allure-results/* /app/reports/ar-results/ 2>/dev/null || true && \
    cp -r /app/target/surefire-reports /app/reports/ar-results/ 2>/dev/null || true && \
    echo "=== Merging test results ===" && \
    mkdir -p /app/reports/allure-results && \
    cp -r /app/reports/en-results/* /app/reports/allure-results/ 2>/dev/null || true && \
    cp -r /app/reports/ar-results/* /app/reports/allure-results/ 2>/dev/null || true && \
    echo "=== Generating combined Allure report ===" && \
    (cd /app && mvn allure:report -B -Dallure.results.directory=reports/allure-results 2>/dev/null || echo "⚠️ Could not generate combined report") && \
    cp -r /app/target/allure-report /app/reports/ 2>/dev/null || true && \
    if [ $EN_EXIT_CODE -ne 0 ] || [ $AR_EXIT_CODE -ne 0 ]; then \
        echo "❌ Test execution failed: EN exit code=$EN_EXIT_CODE, AR exit code=$AR_EXIT_CODE"; \
        exit 1; \
    else \
        echo "✅ All tests completed successfully"; \
        exit 0; \
    fi

