# Product Requirements: Payment Reconciliation Service

**Status:** business rules agreed (December 2026). The data model and API are in
[DESIGN.md](DESIGN.md). Nothing below is built yet.

## 1. Problem
Money arrives as payments, while what is owed is recorded as invoices. Someone has to work out
which payment settles which invoice. Doing that by hand is slow and error-prone.

### Users
An internal finance tool for **one company**, the one that is owed money. Its paying customers do
not use it ([ADR 0006](adr/0006-single-company.md)).

| User | Kind | Uses it to |
|---|---|---|
| Billing or ERP system | system | send invoices |
| Bank feed or payment channel | system | send payments and report returned ones |
| Accounts receivable analyst | person | work the review queue, reverse wrong matches |
| Finance manager or controller | person | oversee exceptions and write-offs |
| Auditor | person | see why money was applied where it was |
| Operations or support | person | run reconciliation and investigate failed runs |

The service does not yet tell these apart. Until authentication exists, actions record what happened
and when, but not **who** did it, so the audit trail is incomplete.

## 2. Goals
- Record open invoices and incoming payments.
- Match payments to invoices by explicit, repeatable rules.
- Stay correct when requests are retried or arrive concurrently.
- Show the design reasoning, not only the finished features.

## 3. Out of scope for now
- **Authentication and authorization.** The API is open to anyone who can reach it
  ([ADR 0001](adr/0001-defer-authentication.md)).
- **Several companies sharing the service** ([ADR 0006](adr/0006-single-company.md)).
- Moving money or integrating with a bank or payment gateway.
- A user interface beyond Swagger UI.
- Multi-region or high-availability deployment.

## 4. Business rules

### 4.1 Records and money
- An invoice is identified by a unique invoice number. A payment is identified by its source (the
  bank account or channel it came from) and a reference that is unique within that source. Both
  carry a customer id. A reference already in use is rejected.
- Amounts are decimals with an ISO 4217 currency code. Several currencies are supported with **no
  conversion**: a payment only matches an invoice in the same currency.

### 4.2 When matching runs
A scheduled job runs reconciliation over everything still open. A "run now" endpoint does the same
on demand. Runs never overlap.

### 4.3 Matching order
Matching works on an invoice's outstanding balance. A run finishes each tier for all payments
before starting the next, taking payments oldest first.

1. **Memo:** the payment quotes the invoice number, and the customer is the same.
2. **Exact amount:** same customer, amount equal to the outstanding balance.
3. **Within tolerance:** same customer, amount close to the outstanding balance.

In tiers 2 and 3, candidates are ranked by closest amount, then earliest due date. A single best
candidate is matched automatically. A tie goes to manual review.

A memo never falls through to the amount tiers:

| The memo names | Result |
|---|---|
| an unknown invoice | stays unmatched, and later runs try again |
| another customer's invoice, a paid invoice or one in another currency | manual review |

### 4.4 Amount differences
The tolerance is a percentage of the outstanding balance (0.5% by default) limited by a fixed cap
per currency, whichever is **lower**. A currency without a cap has no tolerance.

- Within tolerance, short or over: the invoice is settled and the difference is stored on the match.
- Short by more than the tolerance: accepted as a partial payment when the memo identifies the
  invoice. An invoice may receive several payments.
- Over by more than the tolerance: manual review.
- A payment settles at most one invoice.

### 4.5 Manual review
A user can list payments awaiting review with their candidates, then confirm one or reject them.
A rejected pairing is never proposed again.

### 4.6 Reversal
Matches are never deleted. Reversing one restores the invoice's balance and keeps the original with
the time and reason.
- **Wrong match:** the payment becomes unmatched, and that pairing is not proposed again.
- **Returned payment** (for example a bounced one): any match is reversed and the payment is never
  matched again.

### 4.7 Retries and batches
- Create requests carry an `Idempotency-Key` header. Repeating a request returns the original
  response.
- A batch succeeds or fails as a whole, with at most 500 items.
- Keys are kept for 24 hours. After that, the unique references still stop duplicates.

### 4.8 Visibility
A user can list unmatched and review payments, and see for every match the tier, the difference,
the run and the time, including reversed ones.

## 5. Known limitations
Accepted for now.

| Limitation | Effect |
|---|---|
| One payment settles at most one invoice | A transfer covering several invoices has to be handled outside the service |
| No customer credit or refunds | The excess of a confirmed overpayment is only recorded as a difference, and a duplicate payment can only be rejected |
| Memos are compared exactly | `inv 1001` does not match `INV-1001` |
| Unmatched payments do not age | One naming an unknown invoice waits until a person acts |
| No related customers | A parent company paying for a subsidiary goes to review |
