# Stage 1: Build shared proto module first
FROM maven:3.9.9-eclipse-temurin-21 AS proto-builder
WORKDIR /proto
COPY careflow-grpc-proto/pom.xml .
COPY careflow-grpc-proto/src ./src
RUN mvn clean install -DskipTests

# Stage 2: Build patient-service (using the installed proto module)
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY --from=proto-builder /root/.m2 /root/.m2
COPY patient-service/pom.xml .
COPY patient-service/src ./src
RUN mvn clean package -DskipTests

# Stage 3: Run
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /app/target/patient-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 4000
ENTRYPOINT ["java", "-jar", "app.jar"]