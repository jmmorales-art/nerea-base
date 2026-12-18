# Nerea Base Project Context

## Current project status

The repository is in early backend development on the `develop` branch. The current working tree includes local changes for the initial Identity implementation and database configuration. The backend is a single Maven module. The approved [roadmap](roadmap.md) defines the sequence for expanding the reusable foundation.

## Implemented capabilities

- Java 25 and Spring Boot 4.1.1 backend with Maven Wrapper, Spring MVC, Actuator, and a basic `/api/health` endpoint.
- Application metadata configuration and a shared REST exception handler with an API error payload.
- PostgreSQL and Flyway configuration with Hibernate schema validation and Open Session in View disabled.
- An initial Flyway migration defining users, roles, permissions, and their relationships.
- Identity domain objects, JPA entities, repository interfaces, mappers, and an internal service for user lookup and save operations.

## Current development phase

Phase 1, backend stabilization and test isolation, is the next implementation phase. Initial Identity persistence code is already present in the working tree. Identity management and security remain pending.

## Pending tasks

- Externalize the database endpoint and account settings, and define profiles for local development, tests, and deployment.
- Create database-free tests and choose an isolated PostgreSQL integration test strategy. Docker and Testcontainers are options subject to approval of any new dependencies.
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

- The default configuration targets Supabase and enables Flyway. The context test has no dedicated test profile, so it can inherit the remote datasource configuration.
- The catch-all exception handler returns an error payload containing status 500 and the raw exception message without explicitly setting the HTTP response status.
- `UserService` depends directly on JPA persistence types, and its save path does not enforce password hashing. Keep credential-writing APIs pending until hashing is enforced.

## Test and build status

The source tree contains one `@SpringBootTest` context-loading test. No build, tests, or database migrations were run for this checkpoint, and Supabase was not accessed. Current build and test results remain unverified for the working tree.

## Next recommended task

Propose the Phase 1 configuration and test split for approval. Remove the remote database target from the default test path, make the first HTTP tests run without a database, and select an isolated PostgreSQL strategy before wiring persistence tests into CI.
