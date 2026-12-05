# AidFlow: A Java-Powered Logistics Engine

**Live Deployment:** [https://aidflow-eydg.onrender.com/](https://aidflow-eydg.onrender.com/)

When a disaster strikes, chaos is the default state. Relief coordinators face a paralyzing volume of competing demands: which zone gets resources first? What happens when a supply route is flooded? How do you track inventory when every second counts?

Most solutions are static databases—glorified spreadsheets requiring manual entry and human intuition. I wanted to build something that could *think*, calculate, and optimize. I wanted to build the engine.

### The Architecture of Resilience

At its core, AidFlow is a testament to the power of **Pure Java**. While the web industry leans on heavy frameworks like Spring Boot, this project proves that the Java standard library is powerful enough to run a production-grade, full-stack application.

The system is built on a strictly decoupled, three-tier architecture:

*   **The Engine (Java Backend):** Built entirely using Java 17 and the `com.sun.net.httpserver` module. It's a custom RESTful API handling all business logic, algorithmic routing, state management, and JSON serialization. No hidden magic—just raw Java classes and HTTP handlers.
*   **The Command Center (Web Frontend):** A responsive, single-page dashboard built with standard HTML5, CSS3, and Vanilla JavaScript. It acts as a pure View layer, rendering the JSON data provided by the Java backend. 
*   **The Memory (SQLite Persistence):** A local SQLite database managed via a custom JDBC Repository pattern. This ensures ACID compliance for all inventory and dispatch state mutations, bridging the gap between in-memory Java objects and persistent storage.

### The Algorithms (The Java Advantage)

The true value of this system lies not in its interface, but in the Java logic running beneath it.

*   **The Priority Engine:** The Java backend calculates a weighted `PriorityScore` using a custom algorithm: `(Danger Level Base + Population)`. A CRITICAL coastal flood will always outrank a HIGH threat in a smaller district.
*   **Constraint-Based Routing:** The backend models physical logistics. If a supply route is flooded, the Java dispatch engine halts allocation (marking it `BLOCKED`) and triggers a reroute suggestion algorithm to optimize resources to the next highest-priority reachable area.
*   **Discrete Event Simulation:** The "Simulate Day" feature is a Java-based probabilistic risk model. It assigns flood risks to geographic zones and automatically generates new demands based on demographics, allowing coordinators to run "what-if" scenarios.
*   **Relational Persistence:** All state changes are synchronized to SQLite in real-time. A custom unchecked `DatabaseException` ensures the application doesn't crash if the database drops.

### Deployment & Operations

To prove this custom Java server could survive in the real world, it was containerized using **Docker** and deployed to **Render**. The `Dockerfile` builds a lightweight Alpine Linux image, compiles the Java source code inside the container, and binds to the platform's dynamic `$PORT`.

```dockerfile
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
RUN chmod -R 777 /app
COPY . .
RUN javac -cp "sqlite-jdbc-3.45.1.0.jar:slf4j-api-1.7.36.jar:slf4j-simple-1.7.36.jar" *.java
CMD ["java", "-cp", ".:sqlite-jdbc-3.45.1.0.jar:slf4j-api-1.7.36.jar:slf4j-simple-1.7.36.jar", "WebServer"]
