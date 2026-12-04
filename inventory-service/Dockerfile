FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/*.jar inventory-service-0.0.1-SNAPSHOT.jar

EXPOSE 8093

ENTRYPOINT ["java", "-jar", "inventory-service-0.0.1-SNAPSHOT.jar"]