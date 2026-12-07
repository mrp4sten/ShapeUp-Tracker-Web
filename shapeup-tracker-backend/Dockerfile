# Builds the API from source, so only Docker is needed on the machine.
# Uses the Maven image instead of ./mvnw: the wrapper's checksum is for the .zip, but inside Linux images it downloads the .tar.gz.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
# Dependencies first: this layer is reused until the pom changes
RUN mvn -q -B dependency:go-offline
COPY src src
# Tests need Docker (Dev Services), so they run outside the image build: ./mvnw verify
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:21-jre
# XeLaTeX for the PDF export
RUN apt-get update \
    && apt-get install -y --no-install-recommends texlive-xetex texlive-latex-recommended texlive-fonts-recommended lmodern \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
RUN useradd --system --create-home app
COPY --from=build --chown=app /build/target/quarkus-app/ ./
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]
