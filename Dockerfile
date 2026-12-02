# ─── Estágio único: build + runtime ─────────────────────────
FROM eclipse-temurin:17-jdk AS builder
WORKDIR /workspace

# Copia o monorepo
COPY . .

# Instala Node (via plugin frontend-maven-plugin — não precisas de instalar manualmente)
# Dá permissão ao wrapper
RUN chmod +x mvnw

# Build: Maven orquestra Angular + Java
RUN ./mvnw -pl backend clean package -DskipTests

# ─── Runtime ────────────────────────────────────────────────
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=builder /workspace/backend/target/sespe-agent-*.jar app.jar

EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod
CMD ["java", "-jar", "/app/app.jar"]