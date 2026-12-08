# ADR 0003: Reconcile in scheduled runs

**Status:** proposed (December 2026)

## Context
Matching could happen as each payment arrives or in batches. A batch sees all candidates at once and
keeps payment intake simple.

## Decision
Run reconciliation on a schedule, with a "run now" endpoint using the same service. A lock row in
the database allows one run at a time. Each match is its own transaction. Invoices and payments use
optimistic locking, and `payment_match.active_payment_id` is unique.

## Consequences
- A new payment is not matched until the next run.
- The lock holds across several application instances, and needs a timeout so that a crashed run
  does not block later ones.
- A failed run keeps the matches already committed; the next run picks up the rest.
- A manual confirmation can collide with a run, and one of them gets a conflict.
