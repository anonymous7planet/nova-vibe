# 빌드: ./gradlew :infra:nova-config-server:bootJar  (또는 ./gradlew bootJar)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY build/libs/*.jar app.jar
EXPOSE 8888
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
