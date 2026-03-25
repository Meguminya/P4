FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

COPY demo/gradle gradle
COPY demo/gradlew demo/gradlew.bat demo/
COPY demo/build.gradle demo/settings.gradle ./

RUN chmod +x gradlew && ./gradlew dependencies --no-daemon || true

COPY demo/src src

RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8080

ENV TZ=Asia/Shanghai

ENTRYPOINT ["java", "-jar", "app.jar"]
