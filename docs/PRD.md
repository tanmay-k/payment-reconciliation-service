# Product Requirements: Payment Reconciliation Service

**Status:** draft. The business rules are still to be decided.

## 1. Problem
Money arrives as payments, while what is owed is recorded as invoices. Someone has to work out
which payment settles which invoice. Doing that by hand is slow and error-prone.

## 2. Goals
- Record open invoices and incoming payments.
- Match payments to invoices by explicit, repeatable rules.
- Stay correct when requests are retried or arrive concurrently.
- Show the design reasoning, not only the finished features.

## 3. Out of scope for now
- **Authentication and authorization.** The API is open to anyone who can reach it
  ([ADR 0001](adr/0001-defer-authentication.md)).
- Moving money or integrating with a bank or payment gateway.
- A user interface beyond Swagger UI.
- Multi-region or high-availability deployment.

## 4. Open questions

| Topic | Question |
|---|---|
| Data model | What identifies an invoice and a payment, and how are amounts and currencies stored? |
| Matching | Which signals link a payment to an invoice, and in what order of trust? |
| Ambiguity | What happens when more than one invoice qualifies? |
| Differences | Are underpayments, overpayments or partial payments accepted? |
| Retries | How is a repeated request recognised, and what does it get back? |
| Batches | Do batch requests succeed as a whole or item by item? |
| Concurrency | How do we stop two payments settling the same invoice? |
| Visibility | What can a user ask about unmatched payments and past decisions? |
