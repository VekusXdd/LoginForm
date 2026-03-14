FROM thyrlian/android-sdk:latest

WORKDIR /app

COPY . .

RUN chmod +x ./gradlew

RUN ./gradlew assembleDebug --no-daemon
