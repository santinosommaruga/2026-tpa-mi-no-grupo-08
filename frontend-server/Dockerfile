FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app
ARG SERVICE_NAME=frontend-server
COPY . .
RUN mvn clean package -pl ${SERVICE_NAME} -am -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre
WORKDIR /app
ARG SERVICE_NAME=frontend-server
COPY --from=builder /app/${SERVICE_NAME}/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]