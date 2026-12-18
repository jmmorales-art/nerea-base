# Nerea Base — Agent Instructions

## Project purpose

Nerea Base is a reusable technical foundation for building independent applications.

The project must remain generic and must not contain business logic specific to derived applications.

## Architecture

- Read and follow `docs/architecture.md`.
- Respect the existing architectural decisions.
- Use modular design and pragmatic hexagonal architecture.
- Apply DDD selectively.
- Keep the domain independent from Spring, JPA and external infrastructure whenever practical.
- Define clear module boundaries.
- Avoid unnecessary abstractions and overengineering.
- Do not impose a specific deployment topology.

## Technology stack

- Java 25.
- Spring Boot.
- Maven.
- PostgreSQL.
- Flyway.
- Angular for future frontend development.

Do not change technology versions or introduce dependencies without justification and approval.

## Development standards

- Follow SOLID principles.
- Use constructor-based dependency injection.
- Prefer clear and maintainable code.
- Use English for class names, methods, variables and technical documentation.
- Use Spanish when communicating with the developer.
- Do not expose JPA entities directly through REST APIs.
- Keep business logic outside controllers.
- Define explicit transaction boundaries.
- Include automated tests for new functionality.

## Security

- Never store plaintext passwords.
- Never expose credentials or secrets.
- Never log passwords, password hashes, tokens, credentials, private keys or other secrets. This rule overrides every profile, log level and diagnostic policy, including FULL.
- Log only reviewed metadata. Never log raw request data, headers, connection strings, SQL parameters, arbitrary exception messages, causes, suppressed messages, context values or object dumps. Keep secrets out of toString() and generated representations.
- Preserve the console safeguards and test changes with synthetic canaries across all logging policies. Never use real credentials in tests, commands or reports.
- Externalize environment-specific configuration.
- Do not connect to Supabase or execute database migrations without explicit authorization.
- Do not modify previously applied Flyway migrations.

## Workflow

1. Analyze the existing implementation.
2. Identify affected modules and files.
3. Propose an implementation plan.
4. Explain relevant architectural decisions.
5. Wait for developer approval.
6. Implement only the approved changes.
7. Execute authorized tests.
8. Report modified files, test results and outstanding issues.

## Git

- Preserve existing uncommitted changes.
- Do not automatically commit or push changes.
- Do not create or delete branches without authorization.
- Never discard developer changes.

## Documentation

- Keep technical documentation consistent with the implementation.
- Do not modify architectural decisions without approval.
- Clearly distinguish implemented functionality from planned functionality.
- Update `docs/project-context.md` after every completed development task.

## Language conventions

- Use English for source code, comments, JavaDoc,
  technical documentation and commit messages.
- Always communicate with the developer in Spanish.
- Provide explanations, implementation plans,
  technical analysis and task summaries in Spanish.
