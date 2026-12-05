FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY src .
RUN javac -cp "sqlite-jdbc-3.45.1.0.jar:slf4j-api-1.7.36.jar:slf4j-simple-1.7.36.jar" *.java
CMD ["java", "-cp", ".:sqlite-jdbc-3.45.1.0.jar:slf4j-api-1.7.36.jar:slf4j-simple-1.7.36.jar", "WebServer"]