# ADR 0002: Tiered, deterministic matching

**Status:** proposed (December 2026)

## Context
Signals linking a payment to an invoice differ in reliability, and a wrong match is worse than a
missing one.

## Decision
Match in tiers (memo, exact amount, amount within tolerance), finishing each tier before the next.
Require the same customer in every automatic tier, and cap the percentage tolerance with a fixed amount
per currency. Rank by closest amount then earliest due date, and
send ties to manual review. Details are in [PRD.md](../PRD.md#43-matching-order).

## Consequences
- The same data always produces the same result.
- A strong signal is never lost to a weaker one claiming the invoice first.
- Some payments need a person, including legitimate ones paid on another customer's behalf.
- A write-off made without review is bounded by the cap.
