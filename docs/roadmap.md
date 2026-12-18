# Nerea Base Roadmap

Nerea Base provides a reusable technical foundation for independent applications. The initial backend runs as a single Spring Boot application. Derived applications choose their own deployment topology and supply their own business rules.

## Current repository status

| Area | Present in the working tree | Pending |
|---|---|---|
| Backend | Java 25, Maven Wrapper, Spring Boot 4.1.1, Spring MVC, Actuator, and the health endpoint | Basic CI |
| Persistence | PostgreSQL and Flyway configuration, Hibernate schema validation, and an initial identity migration | Isolated migration verification and explicit transaction boundaries |
| Identity | Domain objects, JPA entities, repositories, mappers, and a user lookup and save service | Application ports, management APIs, assignment workflows, and enforced password hashing |
| Tests | Database-free mapper, lookup and HTTP tests, disabled context IT | Isolated persistence coverage, followed by end-to-end coverage where appropriate |
| Other capabilities | Planned in project documentation | OpenAPI, Spring Security, audit, Angular, file management, notifications, and release automation |

See [Project Context](project-context.md) for verified results and pending work.

## Phase 1 — Backend stabilization and test isolation

- **1.1 Local infrastructure (implemented).** Run PostgreSQL 17 with root Compose, loopback publishing, a health check and persistent storage. Share one ignored .env with IntelliJ. Keep local, test and prod configuration separate. Require explicit migration authorization.
- **1.2 Database-free tests (implemented).** JUnit covers Identity mappings and lookups. MockMvc tests cover health and error responses independently of persistence.
- **1.3 HTTP errors (implemented).** [RFC 9457 responses](api-errors.md) preserve HTTP status and MVC headers. Identity handles missing users before the global fallback. Typed configuration controls language selection and console diagnostics. Module codes stay stable across translations.
- **1.4 CI and integration (pending).** Evaluate Testcontainers for isolated PostgreSQL and obtain dependency approval before enabling the context IT. Document test commands and introduce basic CI for the Maven build and database-free tests. Add the isolated persistence suite to CI once the strategy and migration execution are authorized.
- **Dependencies.** Existing Maven Wrapper, backend, and Flyway scripts. Approval of any new dependencies and migration execution, and a CI runner.
- **Acceptance criteria.** Local Compose reaches healthy status and retains data across restarts. The default test command and basic CI run without deployment credentials or access to Supabase. Authorized persistence tests target only disposable PostgreSQL and verify Flyway plus Hibernate validation. HTTP tests verify health, a representative client error, and a sanitized response with HTTP status 500.

## Phase 2 — Hexagonal architecture consolidation

- **Tasks.** Establish domain, application, infrastructure, and web boundaries in Identity. Move JPA access behind application-facing repository ports and keep entity mapping inside persistence adapters. Define transaction boundaries around use cases and document module contracts.
- **Dependencies.** Phase 1 test baseline and existing identity models, mappings, repositories, and schema.
- **Acceptance criteria.** Identity use cases run in unit tests with in-memory port implementations and without Spring or JPA. The domain has no Spring or JPA dependencies. Persistence tests preserve existing lookup and save behavior. HTTP boundaries use explicit DTOs.

## Phase 3 — User, role, and permission management

- **Tasks.** Define lifecycle, validation, and uniqueness rules. Implement user and role management, permission catalog access, and assignment and revocation through application use cases and DTO-based APIs. Hash passwords before persistence and map duplicate and missing-resource cases to stable API errors. Introduce OpenAPI for the management contracts, covering schemas, validation errors, and status codes.
- **Dependencies.** Phases 1 and 2, the identity schema, and approval of the credential write design and any new password-hashing or OpenAPI tooling dependencies. External exposure of administrative APIs depends on Phase 4.
- **Acceptance criteria.** Tests cover management operations, duplicate and missing resources, repeated assignment requests, and effective permission resolution. Assignment changes are atomic. Stored credentials are hashes, and passwords and hashes stay out of responses and logs. The OpenAPI document matches the implemented REST contract.

## Phase 4 — Authentication and authorization with Spring Security

- **Tasks.** Select and document the authentication and session or token model. Integrate Spring Security with identity use cases and stored password hashes. Define public routes, enforce permissions, establish expiry and invalidation behavior, and configure browser protections appropriate to the credential transport. Document security schemes and error responses in OpenAPI.
- **Dependencies.** Phase 3 supplies credential verification data and effective permissions. Introducing Spring Security and choosing the authentication model require approval.
- **Acceptance criteria.** Integration tests cover successful and failed authentication, expired or invalid credentials, and permission enforcement. Protected routes return 401 for missing or invalid authentication and 403 for insufficient permission. Administrative operations require authorization, and OpenAPI describes these requirements.

## Phase 5 — Audit

- **Tasks.** Define audit records with actor, action, target, timestamp, outcome, and correlation identifier. Record identity and access changes and selected authentication events. Define persistence behavior for successful, failed, and rolled-back operations. Add restricted, paginated queries, document them in OpenAPI, and make retention configurable.
- **Dependencies.** Phases 2–4 provide module boundaries, identity operations, and authenticated actor context. Schema changes use a new Flyway migration.
- **Acceptance criteria.** Tests verify who performed an identity change, what changed, and when. A rolled-back operation never appears as a successful change. Audit records omit credentials and tokens, and only authorized callers can query them.

## Phase 6 — Reusable Angular frontend

- **Tasks.** Scaffold a reusable application shell, routing, environment-specific API configuration, and shared form and error components. Integrate authentication, access-aware navigation, user and role administration, and the audit view against the documented OpenAPI contracts. Document branding and feature extension points.
- **Dependencies.** Phase 1 error contract and the OpenAPI contracts for the identity, security, and audit APIs from Phases 3–5. Approve the Angular version and initial dependencies before scaffolding.
- **Acceptance criteria.** The frontend builds with reproducible dependencies and a configurable API URL. Browser tests cover sign-in, an authorized administration flow, an expired session, and denied access. Backend authorization also applies to direct API requests. A derived application can add a route and change branding without duplicating the shell.

## Phase 7 — File management

- **Tasks.** Model file metadata and define a storage port with an initial configurable adapter. Implement upload, authorized download, and deletion. Validate filenames, size, and content type. Define recovery for partial failures across storage and metadata persistence, and record file operations through Audit.
- **Dependencies.** Phase 2 for storage boundaries, Phase 4 for access control, and Phase 5 for audit integration. Approve the initial storage adapter and upload limits.
- **Acceptance criteria.** Tests cover upload, download, deletion, invalid uploads, and denied access. Storage keys stay internal. A simulated partial failure leaves a consistent state or a recoverable record that can be retried safely.

## Phase 8 — Notifications

- **Tasks.** Define a generic notification request and a delivery port. Implement one approved channel with configurable templates and provider settings. Persist delivery state, add bounded retries for transient failures, and use idempotency keys to handle repeated requests. Disable live delivery in automated tests.
- **Dependencies.** Phase 2 for module boundaries and adapters. Capabilities that trigger notifications supply their own events or use cases. Approve the initial channel and provider before integration. Phase 7 is needed only if attachments enter scope.
- **Acceptance criteria.** Tests with a fake provider cover template rendering, duplicate requests, transient failures, retry exhaustion, and delivery status. A failed provider call leaves a recoverable state. Tests complete without sending external messages.

## Phase 9 — Application containerization and CI/CD

Future deployment decision: evaluate separate general and error log files, access controls and retention. Current diagnostics use the console.

- **Tasks.** Create reproducible backend and frontend images and optionally extend the Phase 1 Compose setup. Extend the basic CI pipeline with frontend checks, image builds, and versioned artifact publishing from approved refs. Define how deployments receive secrets and run authorized migrations. Document deployment verification and rollback.
- **Dependencies.** Phase 1 CI and test isolation, Phase 6 frontend build, and the runtime configuration contracts for the capabilities included in a release. Approve the registry and deployment targets separately.
- **Acceptance criteria.** CI passes from a clean checkout without production credentials. Release artifacts are traceable to a commit, and deployment instructions cover migration approval, verification, and rollback. Derived applications can deploy the components independently.

## Optional future capabilities

These capabilities are candidates for a future roadmap. Each requires a separate scope and approval before implementation.

- **Multi-tenancy.** Evaluate tenant identification, data isolation, and tenant-aware authorization when a derived application needs them.
- **Internationalization.** Evaluate locale selection, translation management, and locale-aware formatting across the frontend and backend.
- **Dynamic application configuration.** Evaluate which settings can change at runtime and how to validate, authorize, and audit updates.

Across all phases, add automated tests for new behavior, preserve applied Flyway migrations, and obtain approval before changing technology versions, introducing dependencies, connecting to Supabase, or executing migrations.
