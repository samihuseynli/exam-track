FROM eclipse-temurin:17-jre-jammy
ARG JAR_FILE=build/libs/examtrack-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} examtrack.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/examtrack.jar"]