# Stage 1: Build Spring Boot JAR with Maven + Java 21
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src src
RUN ./mvnw clean package -DskipTests -B

# Stage 2: Minimal JRE 21 runtime tuned for Render free tier (512 MB RAM)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

ENV SERVER_PORT=8095
ENV JAVA_TOOL_OPTIONS="-Xmx320m -Xms128m -XX:+UseSerialGC -XX:MaxMetaspaceSize=160m"

EXPOSE 8095
ENTRYPOINT ["sh", "-c", "exec java -Dserver.port=${PORT:-$SERVER_PORT} -jar app.jar"]
