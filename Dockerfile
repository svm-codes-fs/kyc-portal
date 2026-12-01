# Builds and runs the Spring Boot backend. Used by Render (see render.yaml).

# Stage 1: compile the code and package it as one .jar file
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src/main ./src/main
RUN mvn -B -q -DskipTests package

# Stage 2: a small image that only runs the .jar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/kyc-portal-0.0.1-SNAPSHOT.jar app.jar
# Free hosting tiers have about 512 MB of memory, so cap Java's heap
ENV JAVA_TOOL_OPTIONS="-Xmx300m -XX:+UseSerialGC"
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
