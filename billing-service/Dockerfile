FROM maven:3.9.9-eclipse-temurin-21 AS proto-builder
WORKDIR /proto
COPY careflow-grpc-proto/pom.xml .
COPY careflow-grpc-proto/src ./src
RUN mvn clean install -DskipTests

FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY --from=proto-builder /root/.m2 /root/.m2
COPY billing-service/pom.xml .
COPY billing-service/src ./src
RUN mvn clean package -DskipTests

# Stage 3: Run
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /app/target/billing-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 4001
EXPOSE 9001
ENTRYPOINT ["java", "-jar", "app.jar"]