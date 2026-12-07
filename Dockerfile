# syntax=docker/dockerfile:1
FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY beneficiary-service ./beneficiary-service
COPY transfer-service ./transfer-service
COPY chat-bot-service ./chat-bot-service
COPY config-service ./config-service
COPY discovery-service ./discovery-service
COPY gateway-service ./gateway-service
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp package -DskipTests

FROM eclipse-temurin:17-jre
ARG MODULE
WORKDIR /app
COPY --from=build /app/${MODULE}/target/*.jar ./service.jar
ENTRYPOINT ["java", "-jar", "service.jar"]
