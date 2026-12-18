# Nerea Base

Reusable application starter for building business applications quickly and consistently.

Nerea Base provides a common technical foundation that can be reused as the starting point for independent applications, avoiding the need to implement the same infrastructure repeatedly.

## Purpose

The goal of this project is to provide a solid and maintainable base for future applications such as:

* Educational management applications
* Business management applications
* Internal company applications
* SaaS applications

Each application created from this base will remain an independent project and will be able to evolve according to its own business requirements.

## Technology Stack

### Backend

* Java 25
* Spring Boot 4.1.1
* Maven

### Frontend

* Angular

### Database

* PostgreSQL

### Infrastructure

* Docker

## Main Capabilities

The base application will progressively provide common capabilities such as:

* Authentication
* Users
* Roles and permissions
* Audit
* Error handling
* Logging
* Notifications
* File management
* Validation
* Automated tests
* Health checks and observability
* Configuration management

The architecture will also take multi-tenancy into consideration where appropriate.

## Architecture

The backend will follow a modular monolith approach, using principles inspired by:

* Hexagonal Architecture
* Clean Architecture
* Domain-Driven Design

The goal is not to create a framework, but a practical and reusable starting point for new applications.

## Project Structure

The project will progressively evolve towards a structure similar to:

```text
nerea-base/
├── nerea-base-backend/
├── nerea-base-frontend/
├── compose.yaml
├── docs/
└── README.md
```

## Local development

Use JDK 25 and Docker Compose v2. Follow the [local setup guide](docs/local-development.md)
to create the root .env, start PostgreSQL and authorize schema initialization.
For subsequent starts, run `docker compose up -d --wait postgres` and launch
the backend from IntelliJ with the local profile and repository root as the
working directory. Stop the backend and run `docker compose stop postgres`.

## Development

The project is developed incrementally.

Each major capability should follow this cycle:

1. Define the technical decision.
2. Implement it.
3. Add or update tests.
4. Verify the application.
5. Commit the changes.

## Status

🚧 Initial development.

The current version contains the initial Spring Boot backend with:

* Spring Boot 4.1.1
* Java 25
* Maven
* Spring MVC
* Spring Boot Actuator
* Basic health endpoint
* Database-free unit and HTTP tests and local PostgreSQL 17 infrastructure
* [Localized RFC 9457 error contract and extension guide](docs/api-errors.md)
* [Language preferences and console diagnostics](docs/local-development.md#language-and-diagnostics-settings)

Errors default to Spanish. Send `Accept-Language: en` for English. Clients
can use stable codes independently of translations. Use only synthetic data
with local and test FULL logging.
