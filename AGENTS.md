
# AI Development Guidelines

## Project Context

Personal Finance Assistant is a Java 17 and Spring Boot
backend application using PostgreSQL.

The current scope includes user registration,
JWT authentication, persistence and automated testing.

## Development Workflow

1. Understand the requirements and existing implementation.
2. Identify affected components and dependencies.
3. Propose an implementation plan.
4. Obtain confirmation for significant design decisions.
5. Implement changes incrementally.
6. Add or update relevant automated tests.
7. Execute tests and review coverage.
8. Update documentation.

## Architecture Guidelines

- Maintain separation between controllers, services,
  repositories, entities and DTOs.
- Prefer constructor injection.
- Keep business logic within the service layer.
- Use DTOs for API request and response contracts.
- Follow SOLID principles where appropriate.
- Avoid unnecessary abstractions and dependencies.
- Maintain consistent naming and error handling.

## Security Guidelines

- Never hardcode credentials or signing secrets.
- Use environment variables for sensitive configuration.
- Never expose password hashes in API responses.
- Validate incoming requests.
- Enforce authentication and resource ownership.
- Do not weaken security configuration to make tests pass.

## Testing Guidelines

- Use JUnit 5 and Mockito for unit testing.
- Use SpringBootTest and MockMvc for integration testing.
- Use the dedicated PostgreSQL test database.
- Never execute destructive tests against development
  or production databases.
- Cover successful, failure and boundary scenarios.
- Review JaCoCo coverage without prioritising coverage
  percentages over meaningful assertions.

## AI Guardrails

- Inspect existing code before making changes.
- Do not invent APIs, dependencies or requirements.
- Request clarification when requirements are ambiguous.
- Avoid unrelated changes and unnecessary refactoring.
- Investigate root causes rather than suppressing errors.
- Do not claim tests have passed unless they were executed.
- Explain significant implementation decisions.
- Keep documentation aligned with actual functionality.

## Validation

Before considering a task complete, run:

    ./gradlew clean test jacocoTestReport

On Windows:

    .\gradlew.bat clean test jacocoTestReport

Review test results, coverage and outstanding limitations.
