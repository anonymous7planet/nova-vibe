# 빌드: ./gradlew :infra:nova-gateway-server:bootJar  (또는 ./gradlew bootJar)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY build/libs/*.jar app.jar
EXPOSE 8000
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
