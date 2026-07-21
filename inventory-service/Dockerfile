# NOTE: build context must be the REPO ROOT (multi-module parent), e.g.:
#   docker build -f inventory-service/Dockerfile -t inventory-service .
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY order-service/pom.xml order-service/pom.xml
COPY inventory-service/pom.xml inventory-service/pom.xml
COPY notification-service/pom.xml notification-service/pom.xml
RUN mvn -B dependency:go-offline -pl inventory-service -am || true
COPY . .
RUN mvn -B clean package -DskipTests -pl inventory-service -am

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
USER spring
COPY --from=build /app/inventory-service/target/inventory-service-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
