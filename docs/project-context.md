# Nerea Base Project Context

## Current project status

The repository is in early backend development on the `develop` branch. The backend is a single Maven module. The approved [roadmap](roadmap.md) defines the sequence for expanding the reusable foundation.

## Implemented capabilities

- Java 25 and Spring Boot 4.1.1 backend with Maven Wrapper, Spring MVC, Actuator, and a basic `/api/health` endpoint.
- Application metadata configuration and a shared REST exception handler with an API error payload.
- PostgreSQL and Flyway configuration with Hibernate schema validation and Open Session in View disabled.
- An initial Flyway migration defining users, roles, permissions, and their relationships.
- Identity domain objects, JPA entities, repository interfaces, mappers, and an internal service for user lookup and save operations.

## Current development phase

Phase 1.1 is implemented. [Local development](local-development.md) uses PostgreSQL 17.12 Bookworm in Docker Compose with a persistent volume and loopback port. IntelliJ and Compose share the ignored root .env. Spring uses explicit local, test and prod profiles. Flyway is opt-in and Hibernate validates the schema. Supabase remains an optional remote provider. Identity management and security remain pending.

## Pending tasks

- Expand database-free unit and HTTP tests. Testcontainers and integration test execution remain pending separate approval.
- Correct HTTP error handling and introduce basic CI for the Maven build and database-free tests.
- Consolidate Identity boundaries, add management workflows and password hashing, and document REST contracts with OpenAPI before Angular integration.
- Implement Spring Security, audit, the Angular frontend, file management, notifications, and Docker packaging and release automation in the roadmap order.

## Architectural decisions

- Nerea Base remains generic. Derived applications supply business rules and choose their deployment topology.
- The initial backend is a single Spring Boot application organized by capability.
- Modules use pragmatic hexagonal architecture and selective DDD. Dependencies point toward the application and domain, with Spring, JPA, and external services kept outside the domain where practical.
- REST APIs use DTOs, and application use cases define explicit transaction boundaries. See [Architecture](architecture.md) for the governing decisions.
- Credentials and environment-specific configuration are externalized. Changes to applied schemas use new Flyway migrations, and execution requires explicit authorization.

## Known technical issues

- The full context IT remains disabled until an isolated PostgreSQL instance is available. Remote PostgreSQL version parity is unverified.
- The catch-all exception handler returns an error payload containing status 500 and the raw exception message without explicitly setting the HTTP response status.
- `UserService` depends directly on JPA persistence types, and its save path does not enforce password hashing. Keep credential-writing APIs pending until hashing is enforced.

## Test and build status

Maven package succeeded on JDK 25 with one passing HTTP slice test. The authorized local startup applied V1 once to an empty database. After a PostgreSQL restart the five Identity tables and Flyway history persisted. Hibernate validation and GET /api/health succeeded on both starts. No integration suite ran and Supabase was not accessed.

## Next recommended task

Extend database-free tests and correct HTTP error handling. Plan basic CI and request approval before adding Testcontainers or enabling persistence tests.
