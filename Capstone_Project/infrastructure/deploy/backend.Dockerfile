FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /source
COPY Backend/ .
RUN mvn -B package -DskipTests
FROM eclipse-temurin:17-jre-jammy
ARG MODULE
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/* \
 && groupadd --gid 10001 payroll && useradd --uid 10001 --gid payroll --no-create-home payroll
COPY --from=build /source/${MODULE}/target/${MODULE}-0.1.0-SNAPSHOT.jar /app.jar
USER 10001:10001
ENTRYPOINT ["java","-XX:MaxRAMPercentage=70","-jar","/app.jar"]
