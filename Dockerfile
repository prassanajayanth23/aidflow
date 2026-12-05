FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
RUN chmod -R 777 /app
COPY . .

# Navigate into the src folder to compile the Java files
WORKDIR /app/src
RUN javac -cp "../sqlite-jdbc-3.45.1.0.jar:../slf4j-api-1.7.36.jar:../slf4j-simple-1.7.36.jar" *.java

# Move the compiled classes back to the main app folder
RUN mv *.class /app/

# Go back to the main app folder to run the server
WORKDIR /app
CMD ["java", "-cp", ".:sqlite-jdbc-3.45.1.0.jar:slf4j-api-1.7.36.jar:slf4j-simple-1.7.36.jar", "WebServer"]