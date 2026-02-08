FROM eclipse-temurin:17
COPY target/auth-service.jar auth-service.jar
ENTRYPOINT ["java","-jar","/auth-service.jar"]
