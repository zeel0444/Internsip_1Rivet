FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/*.jar auth-service-0.0.1-SNAPSHOT.jar

EXPOSE 9000

ENTRYPOINT ["java", "-jar", "auth-service-0.0.1-SNAPSHOT.jar"]