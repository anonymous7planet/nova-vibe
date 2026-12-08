# 빌드: ./gradlew :services:nova-order-service:bootJar  (또는 ./gradlew bootJar)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY build/libs/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
