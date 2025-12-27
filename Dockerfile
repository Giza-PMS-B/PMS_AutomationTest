# Multi-stage build for Maven Test Automation Project
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

# Copy pom.xml first for dependency caching
COPY pom.xml .

# Download dependencies (cached layer)
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build project (compile, don't run tests yet)
RUN mvn clean compile -B

# Runtime stage
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Install dependencies for Chrome and ChromeDriver
RUN apt-get update && \
    apt-get install -y \
    wget \
    gnupg \
    unzip \
    curl \
    xvfb \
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

# Install Chrome and ChromeDriver using Chrome for Testing API
# This avoids apt repository issues and ensures matching versions
RUN CHROME_VERSION=$(curl -s "https://googlechromelabs.github.io/chrome-for-testing/last-known-good-versions-with-downloads.json" | grep -oP '"version": "\K[^"]+' | head -1) && \
    if [ -z "$CHROME_VERSION" ]; then \
        CHROME_VERSION="120.0.6099.109"; \
    fi && \
    echo "Installing Chrome version: $CHROME_VERSION" && \
    # Install Chrome
    wget -q "https://storage.googleapis.com/chrome-for-testing-public/${CHROME_VERSION}/linux64/chrome-linux64.zip" -O /tmp/chrome.zip && \
    unzip -q /tmp/chrome.zip -d /opt/ && \
    mv /opt/chrome-linux64 /opt/chrome && \
    ln -s /opt/chrome/chrome /usr/local/bin/google-chrome && \
    chmod +x /usr/local/bin/google-chrome && \
    rm /tmp/chrome.zip && \
    # Install ChromeDriver (matching Chrome version)
    wget -q "https://storage.googleapis.com/chrome-for-testing-public/${CHROME_VERSION}/linux64/chromedriver-linux64.zip" -O /tmp/chromedriver.zip && \
    unzip -q /tmp/chromedriver.zip -d /tmp/ && \
    mv /tmp/chromedriver-linux64/chromedriver /usr/local/bin/chromedriver && \
    chmod +x /usr/local/bin/chromedriver && \
    rm -rf /tmp/chromedriver.zip /tmp/chromedriver-linux64 && \
    # Verify installations
    google-chrome --version && \
    chromedriver --version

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
CMD mvn clean test -B \
    -Dbrowser=${browser:-chrome} \
    -Dheadless=${headless:-true} \
    -DwindowMaximize=${windowMaximize:-true} \
    `[ -n "$baseUrl" ] && echo "-DbaseUrl=$baseUrl"` \
    -DwaitTimeOutSeconds=${waitTimeOutSeconds:-30}


