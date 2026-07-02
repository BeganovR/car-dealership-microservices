FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY storage-service/build/libs/storage-service.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
