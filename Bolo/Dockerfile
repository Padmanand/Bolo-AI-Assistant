# Dockerfile for BOLO Android App Build Environment
FROM eclipse-temurin:17-jdk-jammy

# Set Environment Variables
ENV ANDROID_SDK_ROOT=/opt/android-sdk
ENV ANDROID_HOME=/opt/android-sdk
ENV PATH=${PATH}:${ANDROID_SDK_ROOT}/cmdline-tools/latest/bin:${ANDROID_SDK_ROOT}/platform-tools

# Install Build Essentials & Tools
RUN apt-get update && apt-get install -y --no-install-recommends \
    curl \
    unzip \
    git \
    wget \
    && rm -rf /var/lib/apt/lists/*

# Download & Install Android Command Line Tools
RUN mkdir -p ${ANDROID_SDK_ROOT}/cmdline-tools && \
    curl -o /tmp/cmdline-tools.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip && \
    unzip /tmp/cmdline-tools.zip -d ${ANDROID_SDK_ROOT}/cmdline-tools && \
    mv ${ANDROID_SDK_ROOT}/cmdline-tools/cmdline-tools ${ANDROID_SDK_ROOT}/cmdline-tools/latest && \
    rm /tmp/cmdline-tools.zip

# Accept Android SDK Licenses & Install Required SDK Platforms & Build-Tools
RUN yes | sdkmanager --licenses && \
    sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0"

# Set Working Directory
WORKDIR /app

# Copy Gradle Wrapper & Configs First (for Layer Caching)
COPY gradlew .
COPY gradle ./gradle
COPY build.gradle.kts settings.gradle.kts gradle.properties ./

# Grant Execution Permissions to Gradle Wrapper
RUN chmod +x gradlew

# Download Gradle Dependencies
RUN ./gradlew dependencies --no-daemon || true

# Copy Full Application Source
COPY . .

# Build Android Debug APK
CMD ["./gradlew", "assembleDebug", "--no-daemon"]
