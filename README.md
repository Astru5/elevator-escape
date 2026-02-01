# `ElevatorEscape`

ElevatorEscape is a JavaFX-based simulation project designed to demonstrate elevator escape scenarios.  
It was developed as part of the course CS2212A: Introduction to Software Engineering at the University of Western Ontario.  
The project provides a hands-on example of JavaFX application development, event handling, and basic GUI design.  
It has been developed on a Windows machine using Java version 22 and JavaFX version 25.0.1.

## Get Started

### Acquiring the repository

```powershell
git clone ssh://git@gitlab.sci.uwo.ca:7999/courses/2025/09/COMPSCI2212/group06.git
git checkout main
git status
```

### Getting the latest and greatest

```powershell
git fetch
git pull
```

### Prerequisites

- Java 17 or higher
- Maven 3.8 or higher
- JavaFX SDK (if not bundled with Maven dependencies)

Example of environment verification:

Verify `java` executable:

```powershell
PS D:\src\group06> java --version
java 25.0.1 2025-10-21 LTS
Java(TM) SE Runtime Environment (build 25.0.1+8-LTS-27)
Java HotSpot(TM) 64-Bit Server VM (build 25.0.1+8-LTS-27, mixed mode, sharing)
```

```powershell
PS D:\src\group06> javac --version
javac 25.0.1
```

Verify `Maven` executable:

```powershell
PS D:\src\group06> mvn --version 
Apache Maven 3.9.11 (3e54c93a704957b63ee3494413a2b544fd3d825b)
Maven home: C:\ProgramData\chocolatey\lib\maven\apache-maven-3.9.11
Java version: 25.0.1, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-25
Default locale: en_CA, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

This project uses `JavaFX 25.0.2`, if not already available, please visit <https://openjfx.io/> to download the corresponding executables; such link shall redirect to a download page like <https://gluonhq.com/products/javafx/>

### Build and Run

To build and package the project with tests:

```powershell
mvn clean package
mvn javafx:run
```

To build and package the project without running tests:

```powershell
mvn -DskipTests package
mvn -DskipTests javafx:run
```

To run without packaging:

```powershell
mvn clean javafx:run
```

Clean Build Artifacts:

```powershell
mvn clean
```

To run unit tests for the project:

```powershell
mvn test
```

### Documentation and API Illustration

Generate `javadoc` with `Maven`:

```powershell
mvn javadoc:javadoc
```

The generated files will be located at directory `./target/site/apidocs`. Click `index.html` within such mentioned directory shall present a complete view of detailed implementation.
