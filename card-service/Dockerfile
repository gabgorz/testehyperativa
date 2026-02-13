FROM gradle:8.5-jdk17 AS builder
WORKDIR /workspace

COPY . .

RUN gradle :card-service:clean :card-service:bootJar -x test --no-daemon

FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=builder /workspace/card-service/build/libs/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
