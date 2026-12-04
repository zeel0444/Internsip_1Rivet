FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/*.jar product-service-0.0.1-SNAPSHOT.jar

EXPOSE 8092

ENTRYPOINT ["java", "-jar", "product-service-0.0.1-SNAPSHOT.jar"]