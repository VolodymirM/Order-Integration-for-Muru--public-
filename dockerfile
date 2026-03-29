FROM eclipse-temurin:17-jdk-alpine
ARG JAR_FILE=target/purchaseorderintegration-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} app.jar
COPY src/main/resources/application.properties /config/application.properties
ENTRYPOINT ["java", "-jar", "/app.jar"]