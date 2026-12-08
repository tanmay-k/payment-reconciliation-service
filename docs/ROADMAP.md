# Roadmap

## Phase 0: Foundation (done, PAYR-4)
Project skeleton, CI, Swagger UI, API versioning and a shared error format.

## Phase 1: Requirements and design (in review, PAYR-5)
[Business rules](PRD.md#4-business-rules), [data model and API](DESIGN.md) and
[decision records](adr).

## Phase 2: Core reconciliation (next, PAYR-6)
1. Invoice and payment intake: schema, batch create with idempotency keys, read endpoints (PAYR-9)
2. Reconciliation runs: the three matching tiers, run-now endpoint, run history (PAYR-10)
3. Scheduling: cron job and the single-run lock (PAYR-11)
4. Manual review: candidates, confirm and reject (PAYR-12)
5. Reversal: wrong matches and returned payments (PAYR-13)

## Phase 3: Authentication and authorization (PAYR-7)
For the [users of a single company](PRD.md#users), covering both systems and people. Includes
recording who confirmed, rejected, reversed or ran what
([ADR 0001](adr/0001-defer-authentication.md), PAYR-3).

## Phase 4: Multi-tenancy (possible, PAYR-8)
Only if the service has to serve several companies ([ADR 0006](adr/0006-single-company.md)).

## Backlog
- Customer credit and refunds
- One payment across several invoices
- Memo normalisation and ageing of unmatched payments
- Rate limiting
- Docker and Docker Compose setup
- Risk register
