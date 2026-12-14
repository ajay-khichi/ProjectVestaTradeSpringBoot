# ---- Stage 1: Build WAR with Maven & JDK 21 ----
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app

# Cache dependencies first
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source and build executable WAR
COPY src ./src
RUN mvn clean package -DskipTests -B

# ---- Stage 2: Lightweight Runtime for Render ----
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /app/target/vestatrade.war app.war

ENV SPRING_PROFILES_ACTIVE=prod
ENV PORT=8080

EXPOSE 8080

# Memory tuned for Render Free Tier (512 MB RAM)
ENTRYPOINT ["sh", "-c", "java -Xms128m -Xmx360m -Dserver.port=${PORT} -jar /app/app.war"]
