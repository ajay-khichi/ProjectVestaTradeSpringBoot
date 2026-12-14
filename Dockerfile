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
ENV PORT=10000

EXPOSE 10000

# Memory, GC, and IPv4 binding tuned for Render Free Tier (512 MB RAM, 0.1 vCPU)
ENTRYPOINT ["sh", "-c", "java -Xms64m -Xmx220m -XX:MaxMetaspaceSize=128m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Djava.net.preferIPv4Stack=true -Djava.security.egd=file:/dev/./urandom -Dserver.address=0.0.0.0 -Dserver.port=${PORT} -jar /app/app.war"]
