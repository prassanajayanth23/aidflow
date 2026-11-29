# AidFlow

AidFlow is a Java command-line application designed to manage disaster relief logistics. It handles resource allocation by processing supply requests based on area priority, population size, and road accessibility.

## Design

The system is built using a standard layered architecture.

The user interface handles the console menu and visual data. The core service layer executes the allocation logic in memory, ensuring fast processing. The data layer uses the Repository pattern to abstract SQLite database operations, keeping the core logic independent of the database. Error handling is managed through a custom exception class, which prevents database connection failures from crashing the active session.

## Features

Priority Scoring: Resource requests are ranked using a calculated score combining the area's danger level and population. Higher scores are dispatched first.

Logistics Constraints: The engine accounts for flooded or closed roads. If an area is unreachable, its requests are marked as blocked. The system then suggests rerouting those supplies to the next highest-priority area that is accessible.

Simulation: A built-in simulation mode advances the system by 24 hours. It applies geographic risks to different zones, randomly closes roads based on those risks, and automatically generates new supply demands based on the population.

Data Persistence: All system state, including inventory levels, request statuses, and road conditions, is saved to a local database so the application can resume exactly where it left off.

## Running the Application

To run AidFlow, ensure you have Java installed. You will need three external libraries in the project directory:

sqlite-jdbc-3.45.1.0.jar
slf4j-api-1.7.36.jar
slf4j-simple-1.7.36.jar

If you are using IntelliJ IDEA, add these three jar files to your Project Structure under Libraries and run the Main class.

To run from the command line, use the following commands:

javac -cp ".;sqlite-jdbc-3.45.1.0.jar;slf4j-api-1.7.36.jar;slf4j-simple-1.7.36.jar" src/*.java
java -cp ".;src;sqlite-jdbc-3.45.1.0.jar;slf4j-api-1.7.36.jar;slf4j-simple-1.7.36.jar" Main

For Mac or Linux, simply replace the semicolons with colons.