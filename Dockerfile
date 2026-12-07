# Imagen base con Java 17
FROM eclipse-temurin:17-jdk

# Entorno para Android SDK
ENV ANDROID_SDK_ROOT="/opt/android-sdk"
ENV PATH="${PATH}:${ANDROID_SDK_ROOT}/cmdline-tools/latest/bin:${ANDROID_SDK_ROOT}/platform-tools"

# Instalar herramientas requeridas
RUN apt-get update && apt-get install -y wget unzip && rm -rf /var/lib/apt/lists/*

# Descargar e instalar Android Command Line Tools
RUN mkdir -p ${ANDROID_SDK_ROOT}/cmdline-tools && \
    wget -q https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -O /tmp/cmdline-tools.zip && \
    unzip -q /tmp/cmdline-tools.zip -d ${ANDROID_SDK_ROOT}/cmdline-tools && \
    mv ${ANDROID_SDK_ROOT}/cmdline-tools/cmdline-tools ${ANDROID_SDK_ROOT}/cmdline-tools/latest && \
    rm /tmp/cmdline-tools.zip

# Aceptar licencias de Android SDK e instalar dependencias
RUN yes | sdkmanager --licenses && \
    sdkmanager "platforms;android-35" "build-tools;35.0.0"

# Directorio de trabajo
WORKDIR /project

# Copiar el código del proyecto
COPY . .

# Permisos de ejecución para Gradle
RUN chmod +x ./gradlew

# Comando por defecto: Ejecutar tests y compilar el APK
CMD ["./gradlew", "testDebugUnitTest", "assembleDebug"]
