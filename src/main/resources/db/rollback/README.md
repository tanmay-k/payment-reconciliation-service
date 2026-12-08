# Rollback scripts

Flyway Community has no undo migrations. Pair every `db/migration/V{n}__description.sql`
with `V{n}__description_rollback.sql` here, containing the inverse DDL.

Flyway never runs these. Apply one by hand with the `mysql` client, then delete the
matching row from `flyway_schema_history`.
