FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/*.jar api-gateway-0.0.1-SNAPSHOT.jar

EXPOSE 8090

ENTRYPOINT ["java", "-jar", "api-gateway-0.0.1-SNAPSHOT.jar"]