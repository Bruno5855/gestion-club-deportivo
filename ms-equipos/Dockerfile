FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY club-exceptions/pom.xml /app/club-exceptions/pom.xml
COPY club-exceptions/src /app/club-exceptions/src
RUN mvn -B -f /app/club-exceptions/pom.xml clean install -DskipTests

COPY ms-equipos/pom.xml /app/pom.xml
RUN mvn -B dependency:go-offline
COPY ms-equipos/src /app/src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
