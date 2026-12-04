FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/*.jar customer-service-0.0.1-SNAPSHOT.jar

EXPOSE 8091

ENTRYPOINT ["java", "-jar", "customer-service-0.0.1-SNAPSHOT.jar"]