# Mulin OA Server

## Modules

- `mulin-oa-common`: common utilities and shared config
- `mulin-oa-system`: user, role, department, project, customer modules
- `mulin-oa-workflow`: workflow integration and approval flow
- `mulin-oa-request`: request, purchase, repair, project business modules
- `mulin-oa-admin`: application entry and API controllers

## Runtime

- Java 17
- Maven 3.9+
- MySQL 8
- Redis 7

## Notes

- Current machine still uses Java 8, so upgrade to Java 17 before running the backend.
- Database initialization script: `../db/schema.sql`
