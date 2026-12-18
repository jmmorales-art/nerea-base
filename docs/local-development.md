# Local development

Use JDK 25 (JAVA_HOME), Docker Desktop with Compose v2 and the Maven Wrapper.
Run every command below from the repository root in PowerShell. Spring Boot
runs on the host. Only PostgreSQL runs in Docker.

## First use

Keep an existing .env. For a fresh checkout, generate a unique local password.

```powershell
if (!(Test-Path .env)) {
    $bytes = New-Object byte[] 32
    [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    $password = [BitConverter]::ToString($bytes).Replace('-', '')
    [IO.File]::WriteAllText("$PWD/.env", [IO.File]::ReadAllText("$PWD/.env.example").Replace('POSTGRES_PASSWORD=', "POSTGRES_PASSWORD=$password"))
    Remove-Variable password, bytes
}
git check-ignore .env
docker compose config --quiet
docker ps -a
docker volume ls
```

Check for an existing project, volume or port conflict before first use.
The official PostgreSQL 17.12 Bookworm image initializes a local administrator
and database on an empty volume. Never reuse remote credentials. Changing .env
does not rotate a password in an initialized volume. Keep the file private.
Use simple KEY=value lines and a hexadecimal password so Compose and Spring's
properties loader interpret the file consistently. Avoid printing resolved Compose
configuration. Remove conflicting shell and IDE overrides, especially SPRING_*,
POSTGRES_*, COMPOSE_* and LOCAL_FLYWAY_ENABLED.

## Start PostgreSQL

```powershell
docker compose up -d --wait postgres
docker compose ps
docker compose port postgres 5432
```

Expect 127.0.0.1:5432. If occupied, choose a free POSTGRES_PORT in .env.
The health check verifies readiness. Use the following command to inspect
the actual local database before authorizing a migration.

```powershell
docker compose exec -T postgres psql -U nerea_local -d nerea_base -c "select current_database(), current_user, version(); select tablename from pg_tables where schemaname='public';"
```

## Profiles and migrations

No profile or database endpoint is selected by default. The local profile reads
the root .env through Spring Config Data. The prod profile requires DB_URL,
DB_USERNAME and DB_PASSWORD from the deployment environment. Configure TLS
verification for the provider. DB_MIGRATIONS_ENABLED defaults to false.
Supabase is optional for remote deployments only.

Flyway owns schema creation and evolution. Hibernate validates on startup.
An empty database will fail validation until authorized migrations run.
For an explicitly approved local migration, verify the effective JDBC target,
the volume and the pending scripts first. Set LOCAL_FLYWAY_ENABLED=true in
.env for that startup only, then restore false. Flyway applies all pending
versions. Never edit applied migrations. Do not remove the volume to fix errors.

## IntelliJ IDEA

Open the root project and load nerea-base-backend/pom.xml as Maven.
Start Docker Desktop and run the PostgreSQL commands above in the IDE terminal.
Create an Application run configuration with JDK 25, the backend module
classpath, main class es.nerea.base.NereaBaseBackendApplication, working
directory $PROJECT_DIR$ (the folder containing compose.yaml) and program
arguments `--spring.profiles.active=local --server.address=127.0.0.1`.
Leave database variables unset in the IDE. Run or Debug, then use Stop
before stopping PostgreSQL.

## PowerShell

```powershell
.\nerea-base-backend\mvnw.cmd -f .\nerea-base-backend\pom.xml package
& "$env:JAVA_HOME\bin\java.exe" -jar .\nerea-base-backend\target\nerea-base-backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=local --server.address=127.0.0.1
```

In another terminal, run `Invoke-RestMethod http://127.0.0.1:8080/api/health`.
Expect UP. Stop Java with Ctrl+C. Stop PostgreSQL with
`docker compose stop postgres`. The named volume persists across restarts.

## Tests

```powershell
.\nerea-base-backend\mvnw.cmd -f .\nerea-base-backend\pom.xml test
```

The HTTP slice runs without Docker, deployment credentials or a database.
The full context IT remains disabled pending Testcontainers and explicit
approval for integration tests on disposable PostgreSQL.


## Running a single test

Use JDK 25 and import the Maven project in IntelliJ. Open a class under
src/test/java, click the green gutter icon beside the class or a @Test method,
and select Run or Debug. Use the JUnit runner. No application profile,
.env file or running service is required. After moving packages, rebuild
the module if stale classes cause duplicate bean names.

From the repository root in PowerShell, select a class or a method.

```powershell
.\nerea-base-backend\mvnw.cmd -f .\nerea-base-backend\pom.xml "-Dtest=UserServiceTest" test
.\nerea-base-backend\mvnw.cmd -f .\nerea-base-backend\pom.xml "-Dtest=GlobalExceptionHandlerTest#returnsRealServerError" test
```

JUnit tests use in-memory objects and a mocked repository. @WebMvcTest loads
only MVC components. @ActiveProfiles("test") selects test settings.
HTTP 500 probes deliberately emit ERROR diagnostics. Check the JUnit summary.
See the [HTTP error guide](api-errors.md) for the contract and precedence.

Mockito reads two test-only extensions from src/test/resources/mockito-extensions.
MockMaker selects mock-maker-subclass for interfaces and overridable methods.
Final classes and methods, static methods and constructor mocking are unsupported.
MemberAccessor selects member-accessor-reflection because the default module
accessor still requests instrumentation on JDK 25. Reflection respects Java
module access restrictions. Prefer public interfaces. To verify agent independence,
run Maven test with `"-DargLine=-XX:-EnableDynamicAgentLoading"`.


## Language and diagnostics settings

Edit src/main/resources/application.yaml in the backend module. Profile YAML
overrides individual values. The test override lives under src/test/resources.
Restart the application or rerun the tests after a change.

| Property | Default | Purpose and accepted settings |
|---|---|---|
| nerea.i18n.default-locale | es | Required member of supported-locales, used for unsupported or absent preferences and missing translations |
| nerea.i18n.supported-locales | [es, en] | Non-empty list of locale tags with complete catalogs |
| spring.messages.basename | i18n/common/messages,i18n/identity/messages | Comma-separated module bundle paths |
| spring.messages.encoding | UTF-8 | Translation file encoding |
| spring.messages.fallback-to-system-locale | false | Prevent host locale fallback |
| spring.messages.use-code-as-default-message | false | Keep unresolved keys private |
| nerea.logging.context-policy | MASKED | FULL prints allowed values, MASKED replaces values with ***, OMITTED excludes all context |
| nerea.logging.stacktrace-policy | SANITIZED | FULL or SANITIZED controls technical diagnostics |
| logging.level.es.nerea.base.common.web.error.SafeExceptionLogger | inherited | DEBUG in local and test enables functional diagnostics. ERROR limits output to technical failures |

| Profile | Context | Stack trace |
|---|---|---|
| No override | MASKED | SANITIZED |
| local | FULL | FULL |
| test | FULL | FULL |
| prod | MASKED | SANITIZED |

Use FULL only with synthetic data in controlled environments. Before handling
real data locally set both overrides to MASKED and SANITIZED respectively.
IdentityExceptionHandler authorizes userId, username and email. Each module
passes explicit field names to SafeExceptionLogger.functional. For example,
`diagnostics.functional(error, status, "batchId")` authorizes one field for
that call. Omitting field names excludes all context. Use reviewed constants,
never request keys. Only String and UUID values are eligible. The logger
rejects invalid names and reserved secret-related names even in FULL.
FULL quotes fields and escapes line breaks, tabs, quotes and backslashes so
spaces remain visible. Never put secrets into allowed fields. Unknown keys
and nested objects are excluded. Test each module's policy before adding fields.
External library logging has its own policies.

### Technical trace policies

Both modes write one ERROR event with status, code, route pattern, exception
types, every available stack frame, causes and suppressed exceptions. Repeated
throwables are marked once to break cycles. The context setting applies only
to functional DEBUG events. Technical traces never include the context map.

* SANITIZED omits all exception messages and SQL states. It preserves where
  the exception originated but may lose the specific reason for an outage.
* FULL also renders reviewed diagnostics on each exception in the chain.
  SocketTimeoutException must match `Read timed out` exactly and ConnectException
  must match `Connection refused` exactly. Additional text disqualifies a match.
  SQLException contributes only SQLSTATE followed by exactly five uppercase
  ASCII letters or digits, including 42P01. Format validation does not certify
  that a code is assigned. Consult driver documentation for its meaning.
  SQL, driver text and malformed states are discarded. Unknown failures
  without a recognized diagnostic have the same trace in both modes.

SafeExceptionLogger.safeDiagnostic returns reviewed text or validated codes. Extend it only
with reviewed type and value pairs and negative tests with secret-bearing
variants. Passing a raw Throwable to SLF4J would expose arbitrary nested
messages. Regex redaction cannot reliably identify unknown secrets. Neither
policy detects a secret mistakenly used as a username or embedded in custom
stack frame metadata. Keep credentials and real data out of test fixtures.
Run SafeExceptionLoggerTest.onlyFullIncludesReviewedDiagnostics in IntelliJ
and compare both parameterized runs at the safeDiagnostic breakpoint.

### Debugging from IntelliJ

Use the JUnit gutter icon beside a method and select Debug. For a lookup,
break in UserService.getByEmail and inspect getContext() in the test. For
HTTP, debug IdentityExceptionHandlerTest through IdentityExceptionHandler,
ApiProblemDetails.create and SafeExceptionLogger.functional. For technical
errors debug GlobalExceptionHandlerTest.returnsRealServerError and stop in
handleExceptionInternal and SafeExceptionLogger.trace. Inspect locale, code,
headers and the MockMvc response. Set a breakpoint in DefaultLocaleTest to
compare an English default with the normal Spanish configuration.
