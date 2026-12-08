# ADR 0006: Build for a single company

**Status:** accepted (December 2026)

## Context
The service may later serve several companies. Keeping their data apart relies on knowing who is
calling, and there is no authentication yet ([ADR 0001](0001-defer-authentication.md)).

## Decision
Build for one company, with no tenant id. Add authentication and authorization for its users first,
and consider multi-tenancy after that.

To keep that change contained:
- All database access goes through the repository layer.
- Tolerance settings are looked up in one component.
- The caller's identity, once it exists, can be extended with an organisation.

## Consequences
- Core features are not slowed by isolation that nothing could enforce yet.
- Becoming multi-tenant is a real migration: a tenant id on the tables and in unique constraints
  (invoice numbers, payment references, idempotency keys), existing rows assigned to a first tenant,
  every query filtered and tested for isolation, and per-company tolerance and run locks.
- Revisit before a second company is expected or a large amount of live data builds up.
