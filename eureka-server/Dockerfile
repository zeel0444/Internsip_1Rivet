FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/*.jar eureka-server-0.0.1-SNAPSHOT.jar

EXPOSE 8761

ENTRYPOINT ["java", "-jar", "eureka-server-0.0.1-SNAPSHOT.jar"]