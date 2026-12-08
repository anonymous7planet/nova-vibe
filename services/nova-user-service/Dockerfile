# 빌드: ./gradlew :services:nova-user-service:bootJar  (또는 ./gradlew bootJar)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY build/libs/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
