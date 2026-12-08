# Design: data model and API

**Status:** proposed. Implements the rules in [PRD.md](PRD.md#4-business-rules). Not built yet.

There is no authentication ([ADR 0001](adr/0001-defer-authentication.md)), so records have no owner
and anyone who can reach the API can confirm or reverse a match.

## Data model

Amounts are `DECIMAL(19,4)`, currencies `CHAR(3)`. Every table has a `BIGINT` `id`.

| Table | Columns | Constraints |
|---|---|---|
| `invoice` | invoice_number, customer_id, currency, amount, outstanding_amount, due_date, status, version, created_at | unique invoice_number |
| `payment` | source, payment_reference, customer_id, currency, amount, memo, received_at, status, version, created_at | unique (source, payment_reference) |
| `payment_match` | payment_id, active_payment_id, invoice_id, run_id (null if manual), tier, applied_amount, difference, created_at, reversed_at, reversal_reason | unique active_payment_id |
| `review_candidate` | payment_id, invoice_id, reason, state, decided_at | unique (payment_id, invoice_id) |
| `reconciliation_run` | trigger_type, status, tolerance_percent, tolerance_caps, matched_count, review_count, unmatched_count, started_at, finished_at | |
| `idempotency_record` | idempotency_key, request_hash, response_status, response_body, created_at | unique idempotency_key |
| `reconciliation_lock` | name, run_id, locked_until | unique name; one row |

| Field | Values |
|---|---|
| invoice.status | `OPEN`, `PARTIALLY_PAID`, `PAID` |
| reconciliation_run.status | `RUNNING`, `COMPLETED`, `FAILED` |
| payment.status | `UNMATCHED`, `NEEDS_REVIEW`, `MATCHED`, `RETURNED` |
| payment_match.tier | `MEMO`, `EXACT_AMOUNT`, `TOLERANCE`, `MANUAL` |
| review_candidate.state | `PENDING`, `CONFIRMED`, `REJECTED` |
| payment_match.reversal_reason | `WRONG_MATCH`, `PAYMENT_RETURNED` |

`applied_amount` is how much the match took off the invoice's outstanding balance, and `difference`
is the payment amount minus `applied_amount`. A reversal adds `applied_amount` back.

`active_payment_id` equals `payment_id` until the match is reversed, then becomes null. This allows
one active match per payment while keeping reversed ones.

### Run lock

The migration inserts the single `reconciliation_lock` row. A run takes the lock with one conditional
update, which succeeds only if `locked_until` is null or in the past. It clears the lock when it
ends, only if `run_id` is still its own.

A crashed run leaves the lock to expire. The next run takes it over and marks the old run `FAILED`.
A run that outlasts the timeout could overlap the next one; optimistic locking and the unique active
match still prevent double matching.

## API

| Method and path | Purpose |
|---|---|
| `POST /api/1/invoices` | Create a batch of invoices (`Idempotency-Key` required) |
| `GET /api/1/invoices` | List, filtered by status or customer |
| `GET /api/1/invoices/{invoiceNumber}` | One invoice with its matches |
| `POST /api/1/payments` | Create a batch of payments (`Idempotency-Key` required) |
| `GET /api/1/payments` | List, filtered by status, customer, source or reference |
| `GET /api/1/payments/{paymentId}` | One payment with its matches and candidates |
| `POST /api/1/reconciliation-runs` | Run now |
| `GET /api/1/reconciliation-runs` | Past runs |
| `GET /api/1/reconciliation-runs/{runId}` | One run with its matches |
| `POST /api/1/payments/{paymentId}/confirm` | Match to a chosen invoice |
| `POST /api/1/payments/{paymentId}/reject` | Reject all pending candidates |
| `POST /api/1/matches/{matchId}/reverse` | Undo a wrong match |
| `POST /api/1/payments/{paymentId}/return` | Mark a payment returned, reversing any match |

List endpoints are paged. A single record is created as a batch of one.

Confirming accepts any unpaid invoice in the payment's currency, not only a listed candidate. The
amount rules apply, except that an overpayment settles the invoice and records the excess. It may be
another customer's invoice, since a person has decided.

Reversal names the match, so a repeated request cannot undo a later one.

## Errors

`ErrorResponse` gains an optional `details` list (item index, code, message) so that a rejected
batch can say which items were wrong.

| ErrorCode | Status | When |
|---|---|---|
| `IDEMPOTENCY_KEY_REUSED` | 422 | Same key, different request body |
| `DUPLICATE_REFERENCE` | 409 | Invoice number, or source and payment reference, already in use |
| `RUN_IN_PROGRESS` | 409 | "Run now" while a run is active |
| `CONCURRENT_UPDATE` | 409 | The record changed while being updated |
| `INVALID_MATCH` | 422 | Confirm with a paid invoice, another currency, or a matched or returned payment |
| `MATCH_ALREADY_REVERSED` | 409 | Reversing a match twice |

A missing `Idempotency-Key` or an invalid field returns the existing `INVALID_REQUEST`.

## Configuration

| Property | Default |
|---|---|
| `app.reconciliation.cron` | every 15 minutes |
| `app.reconciliation.lock-timeout` | `10m` |
| `app.reconciliation.tolerance.percent` | `0.5` |
| `app.reconciliation.tolerance.caps` | `USD: 5`, `EUR: 5`, `GBP: 5`, `INR: 500` |
| `app.idempotency.retention` | `24h` |
