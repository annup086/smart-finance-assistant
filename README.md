
# Personal Finance Assistant

A backend application designed to provide personal expense
management and AI-assisted financial insights.

The project is currently in its initial development phase,
with a focus on establishing the backend architecture,
authentication, persistence and automated testing.

## Technology Stack

- Java 17
- Spring Boot 4
- Spring Security
- Spring Data JPA and Hibernate
- PostgreSQL
- JWT (HS256)
- Gradle
- JUnit 5
- Mockito
- MockMvc
- JaCoCo

## Implemented Features

- User registration and login
- Request validation
- BCrypt password hashing
- JWT generation and validation
- Stateless authentication
- Protected REST endpoints
- Global exception handling
- PostgreSQL persistence
- Unit and integration testing
- Automated code coverage reporting

## Architecture

The application follows a layered architecture with clear
separation of responsibilities.

    Client
      |
    Spring Security Filter Chain
      |
    REST Controllers
      |
    Service Layer
      |
    Repository Layer
      |
    PostgreSQL

- Controller: HTTP request handling and validation.
- Service: Business logic and authentication.
- Repository: Database access through Spring Data JPA.
- Entity: Persistence model.
- DTO: API request and response contracts.
- Configuration: Security and application configuration.
- Exception: Centralised error handling.

## API Endpoints

| Method | Endpoint | Authentication |
|--------|----------|----------------|
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |
| GET | /api/users/me | Bearer JWT |

## Security

- Passwords are hashed using BCrypt before persistence.
- JWTs are issued following successful authentication.
- Protected endpoints require a valid signed JWT.
- Authentication is stateless.
- Database passwords and JWT signing secrets are supplied
  through environment variables.
- DTOs prevent password hashes from being exposed in API
  responses.

## Local Setup

### Prerequisites

- Java 17
- PostgreSQL
- Git

The Gradle Wrapper is included in the repository.

### Database Configuration

Create the development and test databases:

    CREATE DATABASE personal_finance_db;
    CREATE DATABASE personal_finance_test_db;

Configure the following environment variables:

| Variable | Description |
|----------|-------------|
| DB_PASSWORD | Local PostgreSQL password |
| JWT_SECRET | Base64-encoded signing key of at least 32 bytes |

Review the database URL and username in
application.properties to match your local environment.

### Run the Application

Windows:

    .\gradlew.bat bootRun

Linux/macOS:

    ./gradlew bootRun

The application runs on port 8080 by default.

## Testing Strategy

### Unit Tests

JUnit 5 and Mockito are used to test authentication
business logic independently of the Spring application
context and database.

Dependencies are mocked to verify business behaviour,
exception handling and dependency interactions.

### Integration Tests

SpringBootTest and MockMvc are used to validate the
authentication workflow across application layers.

Integration tests use a dedicated PostgreSQL database
and exercise:

- User registration and duplicate email handling
- Request validation
- Password hashing
- Successful and unsuccessful authentication
- JWT generation and validation
- Protected endpoint access
- Missing and tampered token rejection

### Code Coverage

JaCoCo generates coverage reports as part of the Gradle
test lifecycle.

Latest coverage results:

| Metric | Coverage |
|--------|----------|
| Instruction coverage | 94% |
| Branch coverage | 100% |
| Line coverage | Approximately 93% |

Coverage is used to identify untested execution paths,
rather than as a standalone measure of software quality.

### Run Tests

Windows:

    .\gradlew.bat clean test jacocoTestReport

Linux/macOS:

    ./gradlew clean test jacocoTestReport

Ensure the test database exists and the required environment
variables are configured before running the tests.

Reports:

- build/reports/tests/test/index.html
- build/reports/jacoco/test/html/index.html

## AI-Assisted Development

AI-assisted development has been used during the
implementation of authentication, security configuration
and automated testing.

The development approach includes:

- Breaking requirements into smaller implementation tasks.
- Discussing architecture and implementation alternatives.
- Reviewing generated code against application requirements.
- Executing tests and validating API behaviour.
- Iteratively refining the implementation.

AI-generated suggestions are treated as implementation
assistance rather than a substitute for engineering
judgement and verification.

## Roadmap

- [x] Initial backend architecture
- [x] User registration and authentication
- [x] JWT-based security
- [x] Unit and integration testing
- [x] Code coverage reporting
- [ ] Expense management
- [ ] Expense categorisation and reporting
- [ ] User-specific resource authorisation
- [ ] Refresh token and session management strategy
- [ ] Spring AI integration
- [ ] Natural language financial queries using tool calling
- [ ] Docker and Testcontainers
- [ ] CI/CD pipeline
- [ ] Cloud deployment
- [ ] Frontend application

## Project Status

Work in progress.

The current implementation establishes the authentication
and backend foundation for future personal finance and
AI-assisted functionality. It is not intended for
production use in its current state.
