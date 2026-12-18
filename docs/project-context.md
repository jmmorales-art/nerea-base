# Nerea Base Project Context

## Current project status

The repository is in early backend development on the `develop` branch. The backend is a single Maven module. The approved [roadmap](roadmap.md) defines the sequence for expanding the reusable foundation.

## Implemented capabilities

- Java 25 and Spring Boot 4.1.1 backend with Maven Wrapper, Spring MVC, Actuator, and a basic `/api/health` endpoint.
- Application metadata and [RFC 9457 error handling](api-errors.md) with module-specific advice, stable codes, Spanish and English translations, and a sanitized global fallback.
- Java-only BusinessException with structurally immutable context. Typed settings control language preferences and independent console context and stack trace policies.
- PostgreSQL and Flyway configuration with Hibernate schema validation and Open Session in View disabled.
- An initial Flyway migration defining users, roles, permissions, and their relationships.
- Identity domain objects, JPA entities, repository interfaces, mappers, and an internal service for user lookup and save operations.

## Current development phase

Phases 1.1 through 1.3 are implemented. [Local development](local-development.md) uses PostgreSQL 17.12 Bookworm in Docker Compose with a persistent volume and loopback port. IntelliJ and Compose share the ignored root .env. Spring uses explicit local, test and prod profiles. Flyway is opt-in and Hibernate validates the schema. Supabase remains an optional remote provider. Identity management and security remain pending.

## Pending tasks

- Testcontainers and integration test execution remain pending separate approval.
- Introduce basic CI for the Maven build and database-free tests.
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
- `UserService` depends directly on JPA persistence types, and its save path does not enforce password hashing. Keep credential-writing APIs pending until hashing is enforced.

## Test and build status

Phase 1.1 verified the authorized local V1 initialization and restart. The Phase 1.2 and 1.3 review reproduced and fixed the annotated 404 becoming 500 and the incorrect 409 classification. After the logging security review, 83 unit and MVC tests passed with Java 25, German JVM defaults and dynamic agent loading disabled. Maven packaged the backend offline. This review used no database, integration tests or remote provider.

The HTTP fallback preserves declared statuses and prefers generic text in the requested language before changing locale. The permanent logging rule applies even in FULL. An authorized context field permits metadata only. FULL traces include format-checked SQLSTATE codes without driver text. SANITIZED omits SQLSTATE. The general console suppresses free text and automatic stack traces. See [console security and external limitations](local-development.md#console-security-boundary).

## Next recommended task

Phase 1.4 remains pending. Plan basic CI and request approval before adding Testcontainers or enabling persistence tests.
