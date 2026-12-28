# One file for all Java services. SERVICE picks which one, for example care-core.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY . .
# The tests run on GitHub for every push (see .github/workflows/test.yml).
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre
ARG SERVICE
# Do not run as the admin user inside the container.
RUN useradd --system careflow
USER careflow
COPY --from=build /src/${SERVICE}/target/${SERVICE}-*.jar /app.jar
ENTRYPOINT ["java", "-Xmx256m", "-jar", "/app.jar"]
