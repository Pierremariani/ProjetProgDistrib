# syntax=docker/dockerfile:1

# ---------- Étape 1 : compilation ----------
FROM gradle:8.14-jdk17 AS builder
WORKDIR /app

# Dépendances d'abord : cette couche reste en cache tant que build.gradle ne change pas
COPY build.gradle settings.gradle ./
RUN gradle dependencies --no-daemon > /dev/null 2>&1 || true

COPY config ./config
COPY src ./src
RUN gradle bootJar --no-daemon -x test

# ---------- Étape 2 : exécution ----------
FROM eclipse-temurin:25-jre-jammy

WORKDIR /app

RUN groupadd --system --gid 10001 app \
    && useradd --system --uid 10001 --gid app --no-create-home app

COPY --from=builder /app/build/libs/app.jar app.jar

USER 10001

EXPOSE 8080

# Limite la mémoire de la JVM au conteneur
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -Djava.io.tmpdir=/tmp"

ENTRYPOINT ["java", "-jar", "/app/app.jar"]