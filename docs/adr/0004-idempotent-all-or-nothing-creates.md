# ADR 0004: Idempotency keys and all-or-nothing batches

**Status:** proposed (December 2026)

## Context
Clients retry after timeouts, and a repeated payment must not be recorded twice.

## Decision
Create requests require an `Idempotency-Key`. The key, a hash of the body and the response are
saved in the same transaction as the records. The same key and body replay the response; a
different body is rejected. A batch is one transaction. Business references stay unique as a
second guard.

## Consequences
- Two concurrent requests with one key cannot both commit.
- A failed request stores nothing and can be retried with the same key.
- One bad item rejects the whole batch, so errors must name the items at fault.
- Expired keys need cleaning up.
