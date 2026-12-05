# \# AidFlow: A Java-Powered Logistics Engine

# 

# \*\*Live Production Deployment:\*\* \[https://aidflow-eydg.onrender.com/](https://aidflow-eydg.onrender.com/)

# 

# \## The Challenge

# 

# When a disaster strikes, chaos is the default state. Relief coordinators face a paralyzing volume of competing demands: which zone gets resources first? What happens when a supply route is flooded? How do you track inventory when every second counts?

# 

# Most solutions to this problem are static databases—glorified spreadsheets that require manual data entry and human intuition. I wanted to build something different. I wanted to build a system that could \*think\*, calculate, and optimize. I wanted to build the engine that sits behind the dashboard.

# 

# That engine is AidFlow.

# 

# \## The Architecture of Resilience

# 

# At its core, AidFlow is a testament to the power and elegance of \*\*Pure Java\*\*. While the modern web development industry often leans on heavy frameworks like Spring Boot or Express.js, this project was built to prove that the Java standard library is powerful enough to power a production-grade, full-stack application on its own.

# 

# The system is built on a strictly decoupled, three-tier architecture:

# 

# 1\. \*\*The Engine (Java Backend):\*\* The heart of the application. Built entirely using Java 17 and the `com.sun.net.httpserver` module, the backend is a custom RESTful API. It handles all the business logic, algorithmic routing, state management, and JSON serialization. There is no hidden magic here—just raw Java classes, interfaces, and HTTP handlers.

# 2\. \*\*The Command Center (Web Frontend):\*\* A responsive, single-page dashboard built with standard HTML5, CSS3, and Vanilla JavaScript. It acts as a pure View layer, rendering the JSON data provided by the Java backend. It features a custom Bento-grid layout and hardware-accelerated animations for a 60fps user experience.

# 3\. \*\*The Memory (SQLite Persistence):\*\* A local SQLite database managed via a custom JDBC Repository pattern. This ensures ACID compliance for all inventory and dispatch state mutations, demonstrating how Java can seamlessly bridge the gap between in-memory objects and persistent storage.

# 

# \## The Algorithms (The Java Advantage)

# 

# The true value of this system lies not in its interface, but in the Java logic running beneath it.

# 

# \*   \*\*The Priority Engine:\*\* Requests are never processed sequentially. The Java backend calculates a weighted `PriorityScore` using a custom algorithm: `(Danger Level Base + Population)`. A CRITICAL coastal flood will always outrank a HIGH threat in a smaller district. The Java engine sorts and processes these requests dynamically.

# \*   \*\*Constraint-Based Routing:\*\* The backend models physical logistics. If a supply route is marked as flooded, the Java dispatch engine halts allocation to that zone (marking it `BLOCKED`) and triggers a reroute suggestion algorithm to optimize resources to the next highest-priority reachable area. 

# \*   \*\*Discrete Event Simulation:\*\* The "Simulate Day" feature is a Java-based probabilistic risk model. It evaluates geographic zones (assigning higher flood risks to coastal areas) and automatically generates new resource demands based on demographic data, allowing coordinators to run "what-if" scenarios.

# \*   \*\*Relational Persistence:\*\* All state changes (inventory depletion, request fulfillment, road closures) are synchronized to the SQLite database in real-time. The Java code uses a custom unchecked `DatabaseException` wrapper to ensure that if the database connection fails, the entire application doesn't crash.

# 

# \## The Deployment (Containerized \& Cloud-Ready)

# 

# To prove that this custom Java server could survive in the real world, it was containerized using \*\*Docker\*\* and deployed to the cloud via \*\*Render\*\*. 

# 

# The `Dockerfile` builds a lightweight Alpine Linux image, compiles the Java source code inside the container, and binds to the cloud platform's dynamic `$PORT` environment variable.

# 

# ```dockerfile

# FROM eclipse-temurin:17-jdk-alpine

# WORKDIR /app

# RUN chmod -R 777 /app

# COPY . .

# RUN javac -cp "sqlite-jdbc-3.45.1.0.jar:slf4j-api-1.7.36.jar:slf4j-simple-1.7.36.jar" \*.java

# CMD \["java", "-cp", ".:sqlite-jdbc-3.45.1.0.jar:slf4j-api-1.7.36.jar:slf4j-simple-1.7.36.jar", "WebServer"]

