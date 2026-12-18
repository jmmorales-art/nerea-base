# Architecture

## Overview

Nerea Base is designed as a reusable technical foundation for building independent applications.

The backend is organized into clearly separated modules with well-defined responsibilities and dependencies.

The initial implementation runs as a single Spring Boot application, but the project does not impose a specific deployment topology on applications derived from this base.

Each derived application can decide whether to use a modular monolith, separate services, or another deployment model according to its requirements.

## Architectural Principles

### Modular Design

The backend is divided into modules based on technical or business capabilities.

Examples include:

* Identity
* Authorization
* Audit
* Notifications
* File management

Modules should have clear responsibilities and should avoid unnecessary dependencies on other modules.

### Hexagonal Architecture

Modules may use the following conceptual layers:

```text
module
├── domain
├── application
├── infrastructure
└── web
```

#### Domain

Contains the core domain model and business rules.

The domain should remain independent from technical infrastructure such as Spring, databases, or external services whenever practical.

#### Application

Contains application use cases and coordinates the execution of business operations.

It defines how the application interacts with the domain and with external dependencies.

#### Infrastructure

Contains technical implementations and integrations.

Examples include:

* Database access
* External services
* File storage
* Email providers
* Messaging systems

#### Web

Contains the external HTTP/API interface.

Examples include:

* REST controllers
* Request and response DTOs
* HTTP-specific error handling
* Web mappers

### Domain-Driven Design

Nerea Base will use DDD principles selectively and pragmatically.

The objective is not to implement every DDD pattern, but to use the concepts that provide real value:

* Bounded contexts
* Entities
* Value Objects
* Aggregates
* Domain services
* Domain events

The complexity of each application should determine how much DDD is appropriate.

## Dependency Direction

Dependencies should generally point towards the domain and application layers rather than towards infrastructure.

A simplified dependency direction is:

```text
Web
 │
 ▼
Application
 │
 ▼
Domain

Infrastructure ─────► Application / Domain
```

Infrastructure-specific details should not leak into the domain model.

## Deployment Topology

Nerea Base does not impose a single deployment architecture.

The initial implementation may run as a single Spring Boot application for simplicity.

Applications derived from Nerea Base may use:

* A modular monolith
* Multiple independent services
* A hybrid architecture

The appropriate model should be selected according to the actual requirements of each application.

## Guiding Principle

Architecture should serve the application.

We prefer simple solutions when they are sufficient and introduce additional infrastructure only when there is a clear technical or business reason to do so.


## Error boundaries and diagnostics

### Permanent security invariant

Passwords, password hashes, tokens, credentials, private keys and other secrets
must never appear in logs. This takes precedence over every environment,
logging level, context policy and stack trace policy, including FULL.
Treat request data, SQL parameters, connection settings, exception messages,
causes, suppressed exceptions and object representations as untrusted.
Keep sensitive fields out of toString(), including generated record methods.
Never pass whole objects, raw context or throwables to a logging call.
Use synthetic regression fixtures across all policies when changing diagnostics.

The project console exposes only event metadata for general loggers.
SafeExceptionLogger is the sole channel for reviewed diagnostic text.
Positive selection avoids trying to infer whether arbitrary text is a secret.
See [operational limits](local-development.md#console-security-boundary).

### Application and web boundaries

Application exceptions use a shared Java-only BusinessException with a module
ErrorCode and optional immutable map structure. Concrete exceptions preserve
meaning across adapters. Explicit public values avoid coupling clients to Java
enum names. HTTP status and presentation belong to web advice. Specific module
advice precedes the global MVC fallback, keeping common code independent of
Identity. RFC 9457 and a small shared renderer replace a proprietary DTO.

Spring MessageSource resolves title and detail at the HTTP boundary. Module
bundles and typed configuration keep translations outside domain code and
avoid a deployment's operating system locale. Context is internal diagnostic
data. Its presence never authorizes publication or logging. An explicit field
allowlist and profile policies limit console output. Arbitrary throwable messages
may contain secrets, so logging the original throwable bypasses protection.

Production planning should evaluate separate general and error log files,
retention and access controls. This is a future decision. Current logging
uses the existing console with no file appenders, rotation or compression.
Each module supplies allowed context field names to the logger at the point
of use. This keeps module semantics outside common code and prevents one
module's field list from automatically authorizing another module's data.
FULL permits exact reviewed diagnostics and structurally valid SQLSTATE codes.
SANITIZED keeps stack frames and causes without messages. The two trace
policies are independent of context visibility and REST language.
See [HTTP errors](api-errors.md) and [configuration](local-development.md).
