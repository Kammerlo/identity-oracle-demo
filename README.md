# Keri-Oracle Demo

This small demo should demonstrate how an identity solution with KERI integrated into cardano could look like. 
It contains two services:
- Application
- Oracle

The Application will create data, which will be used to create interaction events with the KERI Identifier.
Then the application can trigger the oracle. The oracle will then independently collect all data (it has not seend yet) and creates a UTxO. 
This UTxO can then be consumed again from the Application. This should proof that the data was signed with the identifier and known to KERI.

**This is just a minimal example for researching purposes**

Currently missing: The Contract to validate the UTxOs created by the dummy oracle. The application should use this as a reference input to create a new transaction.


### Quick overview
- Modules: `application/` (identity app), `oracle/` (oracle app)
- Each module is a Spring Boot app built with Gradle (JDK 21)
- A top-level `docker-compose.yml` builds and runs all services and wires them on a user network (`keri-net`)

### Prerequisites
- Docker and Docker Compose (v2)
- JDK 21 (for local builds)
- (Optional) Gradle wrapper is included, so you can use `./gradlew`

#### Run with Docker (recommended)
1. Build and start everything:

```bash
cd /path/to/keri-demo
docker compose up -d --build
```

2. View logs:

```bash
docker compose logs -f
# or a single service
docker compose logs -f oracle
```

#### Run services locally without Docker
- Build a single module and run it using the Gradle wrapper:

```bash
cd application
./gradlew bootRun

cd ../oracle
./gradlew bootRun
```

Or build jars and run them:

```bash
./gradlew clean bootJar -x test
java -jar application/build/libs/*.jar
```