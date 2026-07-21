# ============================================================
#   ProfResumeBuilder — Single Container Dockerfile
#
#   Stage 1 (node-builder)  → builds React frontend
#   Stage 2 (java-builder)  → copies React dist into Spring Boot
#                              static folder, compiles JAR
#   Stage 3 (runtime)       → runs only the final JAR
#
#   ONE container · ONE port (8080)
#   Spring Boot serves /api/** and the React app at /
# ============================================================

# ── Stage 1: Build React Frontend ───────────────────────────
FROM node:20-alpine AS node-builder

WORKDIR /frontend

COPY frontend/package.json .
RUN npm install --legacy-peer-deps

COPY frontend/ .
RUN npm run build
# Output: /frontend/dist/


# ── Stage 2: Build Spring Boot JAR ──────────────────────────
FROM eclipse-temurin:17-jdk-alpine AS java-builder

WORKDIR /app

# Copy Maven wrapper first — chmod fixes Windows commit stripping execute bit
COPY backend/mvnw .
COPY backend/.mvn .mvn
COPY backend/pom.xml .

RUN chmod +x mvnw

# Download dependencies (cached layer — only re-runs if pom.xml changes)
RUN ./mvnw dependency:go-offline -B

# Copy backend source
COPY backend/src ./src

# Copy React build output → Spring Boot serves at /
COPY --from=node-builder /frontend/dist ./src/main/resources/static

# Build the JAR (skip tests for Docker build speed)
RUN ./mvnw clean package -DskipTests -B
# Output: /app/target/prof-resume-builder-0.0.1-SNAPSHOT.jar


# ── Stage 3: Runtime ────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine AS runtime

WORKDIR /app

# Security: non-root user
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copy only the JAR — no build tools, no source code
COPY --from=java-builder /app/target/*.jar app.jar

RUN chown appuser:appgroup app.jar
USER appuser

EXPOSE 8080

# Health check — waits up to 40s for Spring Boot to start
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD wget -q --spider http://localhost:8080/api/auth/me || exit 1

# Runtime env vars — pass these at docker run or in Render dashboard:
#   MONGODB_URI      — MongoDB Atlas connection string (required)
#   JWT_SECRET       — strong random string (required)
#   GOOGLE_CLIENT_ID — Google OAuth client ID (optional)
ENTRYPOINT ["java", "-jar", "app.jar"]
