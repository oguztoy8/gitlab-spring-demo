# Spring Boot CI/CD Pipeline Demo

This project demonstrates a complete End-to-End CI/CD pipeline implementation for a Java Spring Boot application. It leverages a self-hosted GitLab Runner, Docker containerization, and advanced quality assurance integrations including SonarQube and JaCoCo.

The pipeline is designed to automate the entire software delivery lifecycle, from code commit to production deployment, featuring automated staging deployments and manual approvals for production.

![GitLab Pipeline](assets/gitlab-pipeline.png)

---

## Project Architecture & Technologies

The solution is built upon an on-premise infrastructure using the following stack:

* **Application Framework:** Java 17, Spring Boot 3.2.4 (Web MVC)
* **Build Automation:** Maven with dependency caching
* **Containerization:** Docker (Multi-stage builds)
* **CI/CD Orchestrator:** GitLab CI (Self-Hosted Runner via Docker Socket Binding)
* **Static Code Analysis:** SonarQube Community Edition
* **Test Coverage:** JaCoCo (Java Code Coverage)

---

## CI/CD Pipeline Workflow

The pipeline configuration (`.gitlab-ci.yml`) is structured into four distinct stages to ensure code quality and deployment stability.

### 1. Build Stage
The application is compiled using a Maven Docker container. To optimize build times, the local Maven repository (`.m2`) is cached between job executions.

### 2. Test & Quality Assurance
This stage executes unit tests and performs static code analysis simultaneously.

* **Unit Testing:** Tests are executed using JUnit 5 and MockMvc. We utilize `@DirtiesContext` to ensure test isolation by resetting the Spring context between tests.
* **Code Coverage:** JaCoCo generates coverage reports. The pipeline parses these reports and displays the coverage percentage directly in the GitLab UI.
* **Static Analysis:** The SonarQube Scanner plugin analyzes the code for bugs, vulnerabilities, and code smells, sending the report to the local SonarQube server.

**Test Coverage Result (91%):**
![Test Coverage](assets/test-coverage.png)

**SonarQube Quality Gate:**
![SonarQube Dashboard](assets/sonarqube-passed.png)

### 3. Deploy Staging (Automated)
Upon a successful build and test phase, the application is automatically deployed to the Staging environment.
* **Port:** 8081
* **Access:** `http://<SERVER_IP>:8081`
* **Strategy:** The existing staging container is stopped and removed before the new version is started.

![Staging Environment](assets/8081.png)

### 4. Deploy Production (Manual Trigger)
Deployment to Production requires manual intervention in the GitLab pipeline interface. This acts as a final approval gate.
* **Port:** 8080
* **Access:** `http://<SERVER_IP>:8080`

![Production Environment](assets/8080.png)

---

## Docker Implementation Details

The project uses a **Multi-Stage Dockerfile** to minimize the final image size and enhance security.

1.  **Build Stage:** Uses the `maven:3.9.6-eclipse-temurin-21` image to compile the application and generate the JAR file.
2.  **Runtime Stage:** Uses a minimal `eclipse-temurin:21-jre-jammy` image.
    * **Security:** A non-root user (`appuser`) is created and used to run the application.
    * **Optimization:** JVM memory limits are configured using `-XX:MaxRAMPercentage`.

```dockerfile
# Stage 1: Build
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src /app/src
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-jammy AS final
RUN groupadd --system appuser && useradd --system -g appuser appuser
WORKDIR /app
COPY --from=build /app/target/*.jar /app/app.jar
EXPOSE 8080
USER appuser
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
```


Technical Configuration Highlights
Socket Binding Strategy
Instead of exposing the insecure Docker TCP port (2375), this project uses Unix Socket Binding. The GitLab Runner mounts the host's /var/run/docker.sock volume. This allows the runner to spawn sibling containers directly on the host system, eliminating the need for Docker-in-Docker (dind) privileged mode and improving performance.

Environment Separation
Staging and Production environments are hosted on the same server but isolated via port mapping:

Staging: Maps host port 8081 to container port 8080.

Production: Maps host port 8080 to container port 8080.

Local Installation
To run this project locally without the CI/CD pipeline:

Clone the repository:

Bash
```
git clone [https://github.com/oguztoy8/gitlab-spring-demo.git](https://github.com/oguztoy8/gitlab-spring-demo.git)
cd gitlab-spring-demo
```
Build the Docker image:

Bash
```
docker build -t demo-app .
Run the container:
```
Bash
```
docker run -p 8080:8080 demo-app
```
Access the application: Open http://localhost:8080 in your browser.