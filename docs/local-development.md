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
