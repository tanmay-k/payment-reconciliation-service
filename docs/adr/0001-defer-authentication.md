# ADR 0001: Defer authentication

**Status:** accepted (December 2026)

## Context
The point of this project is the reconciliation logic. Authentication would add a large amount of
work before any of that exists.

## Decision
Build without authentication or authorization for now. Swagger UI has no Bearer token option.

## Consequences
- Anyone who can reach the service can read and change its data. It must not be deployed to an
  untrusted network.
- There is no concept of a user or owner, so adding one later will need schema and API changes.
- Revisit before any deployment.
