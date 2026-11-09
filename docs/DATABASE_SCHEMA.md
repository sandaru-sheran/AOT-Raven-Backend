# AOTR Database Schema

## Approved schema-management baseline

- **Database:** MySQL 8.0.
- **Migration tool:** Flyway versioned SQL migrations.
- **Encoding and collation:** `utf8mb4` with `utf8mb4_0900_ai_ci`.
- **Timezone:** UTC for application and persisted timestamps.
- **Naming:** lowercase `snake_case` table and column names; migrations use
  `V<version>__<description>.sql`.
- **Storage engine:** InnoDB.
- **Transactions:** service-layer `@Transactional` boundaries over InnoDB
  transactions; repository operations do not define domain transaction policy.
- **Test database:** a MySQL 8.0 instance supplied through
  `AOTR_DATABASE_URL`, `AOTR_DATABASE_USERNAME`, and
  `AOTR_DATABASE_PASSWORD`.
- **Backup baseline:** logical `mysqldump` backup followed by a restore
  rehearsal before release.

Flyway is disabled by default until a database connection is supplied. Set
`AOTR_FLYWAY_ENABLED=true` to apply migrations to the configured MySQL
database. The application uses the same environment-backed connection
properties for Spring JDBC and Flyway; credentials are never stored in this
document or in source code.

For local development, copy `.env.example` to `.env` and set the local MySQL
values there. Spring imports `.env` when present; `.env` is ignored by version
control and must never be committed.

## Migration baseline

`V1__schema_management_baseline.sql` creates only `aotr_schema_metadata` so
that migration setup can be applied and rebuilt independently. Domain tables
are introduced by later tasks and must use subsequent versioned migrations.

## Rebuild and restore rehearsal

1. Provision an empty MySQL 8.0 database and set the three `AOTR_DATABASE_*`
   variables.
2. Set `AOTR_FLYWAY_ENABLED=true` and start the backend to run migrations.
3. Create a logical backup with `mysqldump --single-transaction`.
4. Restore the dump into a fresh database and rerun Flyway validation.

The exact database host, credentials, retention period, and production
backup scheduler remain deployment-specific and are not committed here.
