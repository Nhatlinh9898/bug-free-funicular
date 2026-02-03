FROM openjdk:17-jdk-slim

WORKDIR /app

COPY target/spring-ai-commerce.jar .

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "spring-ai-commerce.jar"]
