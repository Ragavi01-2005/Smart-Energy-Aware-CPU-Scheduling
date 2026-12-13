# Smart Energy-Aware CPU Resource Monitoring and Scheduling System

Starter Maven project for Java 25, JavaFX and OSHI.

## Requirements
- JDK 25
- Apache Maven 3.10.2 (or compatible)
- VS Code with Extension Pack for Java

## Run
Open a terminal in this folder and run:

```bash
mvn dependency:resolve
mvn javafx:run
```

## Current contents
- `pom.xml`: Maven configuration and JavaFX/OSHI dependencies
- `src/main/java/com/osproject/App.java`: first JavaFX test window
- `src/main/resources/`: place CSS and other app resources here

The current application is a starter window only. Later modules will add actual system monitoring,
CPU scheduling simulation, and battery-aware decisions for simulated processes. It does not suspend
or control actual Windows processes.
