FROM eclipse-temurin:21-jre
RUN (command -v curl || (apt-get update \
    && apt-get install --no-install-recommends -y curl \
    && rm -rf /var/lib/apt/lists/*)) \
    && useradd --create-home --uid 10001 app
WORKDIR /home/app
COPY dist/orm-learning-platform.jar application.jar
USER app
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=5s --start-period=40s --retries=6 \
    CMD curl --fail --silent http://localhost:8080/actuator/health/readiness || exit 1
ENTRYPOINT ["java", "-jar", "application.jar"]
