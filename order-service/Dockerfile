FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/*.jar order-service-0.0.1-SNAPSHOT.jar

EXPOSE 8094

ENTRYPOINT ["java", "-jar", "order-service-0.0.1-SNAPSHOT.jar"]