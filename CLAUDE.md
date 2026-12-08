# CLAUDE.md

Guidance for Claude Code when working in this repository.

## Project overview

A Spring Boot 4.2 (Java 21) REST service that matches incoming payments to open invoices, backed by
MySQL. Base package: `com.practice.payment_reconciliation`. Currently a skeleton: the business
rules are in `docs/PRD.md` and the data model and API in `docs/DESIGN.md`. Confirm any rule not
covered there with the owner before implementing it.

**The service is single-company** (`docs/adr/0006-single-company.md`): no tenant ids. Keep database
access in `repository` and tolerance lookup in one component.

**Authentication is out of scope** (`docs/adr/0001-defer-authentication.md`). Don't add Spring
Security or a Bearer scheme unless asked, and mention the gap in docs and Jira tickets where it
matters.

## Build, run, test

```bash
./mvnw clean package -DskipTests   # build (Windows: mvnw.cmd)
./mvnw spring-boot:run             # run (profile: local, needs MySQL on localhost:3306)
./mvnw verify                      # tests and JaCoCo report (H2, no MySQL needed)
```

## Conventions

- **API versioning:** path based, `/api/1/...`. Controllers use
  `@RequestMapping(path = "/api/1", version = "1")`; see `configuration/WebConfig.java`.
- **Errors:** every failure returns `ErrorResponse`. Add an `ErrorCode` entry and throw
  `CustomException` rather than creating new exception types. List endpoint-specific codes with
  `@ApiErrors` so Swagger UI shows them.
- **Layering:** `controller` → `service` → `repository` → `entity`. DTOs are Java records in `model`.
- **Database:** Flyway owns the schema (`ddl-auto: none`). Migrations go in
  `src/main/resources/db/migration`, each paired with a script in `db/rollback`. Tests use H2 with
  `create-drop` and Flyway disabled.
- **Secrets:** read from environment variables. Never commit real values; `.env` is gitignored.
- **JSON:** Jackson 3 (`tools.jackson.*`).

## Workflow

- Jira project `PAYR`. Branch as `task/PAYR-n` or `feature/PAYR-n-short-name`; start commit and PR
  titles with `PAYR-n:`.
- `main` only changes through pull requests, and the `test` CI job must pass.
- The README carries a copyright notice (no open-source license, so don't add one) and a diligence
  statement about AI assistance. Keep both accurate.
