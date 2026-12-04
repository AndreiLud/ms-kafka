# Builds every module once; each service image then copies only its own jar.

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY config-server/pom.xml config-server/
COPY ticket-service/pom.xml ticket-service/
COPY technical-service/pom.xml technical-service/
COPY financial-service/pom.xml financial-service/
COPY config-server/src config-server/src
COPY ticket-service/src ticket-service/src
COPY technical-service/src technical-service/src
COPY financial-service/src financial-service/src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre AS config-server
WORKDIR /app
COPY --from=build /workspace/config-server/target/config-server.jar app.jar
EXPOSE 8888
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM eclipse-temurin:17-jre AS ticket-service
WORKDIR /app
COPY --from=build /workspace/ticket-service/target/ticket-service.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM eclipse-temurin:17-jre AS technical-service
WORKDIR /app
COPY --from=build /workspace/technical-service/target/technical-service.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM eclipse-temurin:17-jre AS financial-service
WORKDIR /app
COPY --from=build /workspace/financial-service/target/financial-service.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
