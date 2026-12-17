## Local Development

### Prerequisites

- Java 21
- Docker and Docker Compose
- Git

### Database Setup

1. Copy `.env.example` to `.env` and configure the database credentials.
2. Start PostgreSQL:

   `docker compose up -d`

3. Configure the `DB_NAME`, `DB_USERNAME` and `DB_PASSWORD` environment variables for the backend application.
4. Start the Spring Boot application using the Maven Wrapper or IntelliJ IDEA.

PostgreSQL is available locally on port `5433`.

Database migrations are automatically managed by Flyway during application startup.

### Health Check

`GET http://localhost:8080/actuator/health`

### Testing

Start the PostgreSQL container and configure the database environment variables before running the Maven verification lifecycle.

Windows: `mvnw.cmd clean verify`

Linux/macOS: `./mvnw clean verify`

Run these commands from the `backend` directory.
