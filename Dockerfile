FROM eclipse-temurin:21-jre-jammy

# Correctifs de sécurité de la base Ubuntu (CVE-2026-136270 : glibc)
RUN apt-get update \
    && apt-get install -y --no-install-recommends --only-upgrade libc6 libc-bin locales \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY target/devnotes-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
