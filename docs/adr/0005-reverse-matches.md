# ADR 0005: Reverse matches instead of deleting them

**Status:** proposed (December 2026)

## Context
Matches can be wrong and payments can bounce. Financial history has to stay explainable.

## Decision
A reversal marks the match with a time and reason and adds its applied amount back to the invoice.
The row is never deleted.

## Consequences
- Every past decision remains visible.
- Queries for current matches must exclude reversed ones.
- A payment can have several matches over time but only one active.
