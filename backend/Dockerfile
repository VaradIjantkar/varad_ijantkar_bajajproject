# Builds any of the four Spring Boot services.
# The service folder is passed in as the SERVICE build argument.

FROM eclipse-temurin:21-jdk AS build
ARG SERVICE
WORKDIR /build

COPY ${SERVICE}/pom.xml ./pom.xml
COPY ${SERVICE}/mvnw ${SERVICE}/mvnw.cmd ./
COPY ${SERVICE}/.mvn ./.mvn
RUN sed -i 's/\r$//' mvnw \
    && chmod +x mvnw \
    && ./mvnw -B -DskipTests dependency:go-offline

COPY ${SERVICE}/src ./src
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
