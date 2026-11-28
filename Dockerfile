FROM maven:3.9.16-eclipse-temurin-17

USER root
RUN apt-get update \
    && apt-get install -y --no-install-recommends chromium chromium-driver \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /workspace
COPY . .

ENV DOCKER_BROWSER=true \
    CHROME_BINARY_PATH=/usr/bin/chromium \
    HEADLESS=true

ENTRYPOINT ["mvn", "--batch-mode"]
CMD ["clean", "test"]
