# Shape Up Tracker

A small, complete template for a full-stack project: a contract-first REST API and an Angular client.

```
db/                          PostgreSQL schema (source of truth for the database)
shapeup-tracker-backend/     Quarkus API, hexagonal architecture
shapeup-tracker-frontend/    Angular 22 + Tailwind CSS 4
docker-compose.yml           Local PostgreSQL + Keycloak
keycloak/                    Keycloak realm `shapeup` (imported on first start)
```

## Run it

```shell
cp .env.example .env                           # choose DB_USERNAME / DB_PASSWORD
cp .env.example shapeup-tracker-backend/.env   # the backend reads its own copy
docker compose up -d                           # PostgreSQL (schema loaded) + Keycloak on :8180
(cd shapeup-tracker-backend && ./mvnw quarkus:dev)       # API on http://localhost:8090 (needs a Keycloak token)
(cd shapeup-tracker-frontend && npm install && npm start) # UI on http://localhost:4200
```

## Users and login

Users live in Keycloak (realm `shapeup`, console at http://localhost:8180 with `KEYCLOAK_ADMIN` from `.env`),
not in this database. The API only validates the bearer token; each project stores the owner's Keycloak id
(`sub`) in `owner_id`, and use cases and tasks inherit it through their project. Anything that is not yours
answers 404. The realm ships a local-only user `dev` / `dev`: delete it before any real deployment.

Already have data? Run `db/migrations/002_project_owner.sql` with the id of the user who should own it
(instructions in the file).

If you already run a PostgreSQL on port 5432, skip `docker compose` and load `db/shapeup.sql` into it.
Reset the compose database with `docker compose down -v`.

## Tests

```shell
(cd shapeup-tracker-backend && ./mvnw verify)         # needs Docker (Dev Services)
(cd shapeup-tracker-frontend && npm test -- --watch=false)
```

## Architecture

**Backend** — `domain` (rules, no framework) → `application` (use cases behind ports) → `framework/adapters`
(REST and persistence). Dependencies point inward only. The OpenAPI file is the contract; controllers
implement the generated interfaces.

| Layer | Tested with |
| --- | --- |
| Domain models | Plain unit tests |
| Application services | Unit tests with the ports mocked (no framework, no DB) |
| REST + persistence | `@QuarkusTest` against a real PostgreSQL |
| Contract | `OpenApiContractTest` keeps the contract and the domain limits aligned |

**Frontend** — feature folders (`features/projects`, `use-cases`, `tasks`) over a `core` layer.

- `core/api`: abstract classes (`ProjectsApi`, …) describe what the UI needs; `Http*Api` classes are the
  adapters. They are bound in one place, `app.config.ts` (dependency inversion).
- Pages load data and own state (signals); forms are presentational and only validate and emit.
- Tests use in-memory API doubles (`core/testing`), so no HTTP and no mocks are needed.
- The backend URL is in `core/api/api-config.ts`. CORS for `http://localhost:4200` is on in the backend dev
  profile; in production set `CORS_ORIGINS`.

## Working test-first

1. Backend: write the failing test (domain → service → controller), then the code. Change `openapi.yaml`
   first for anything that alters the API, then mirror it in `frontend/src/app/core/models`.
2. Frontend: add the API method and its spec in `http-apis.spec.ts`, then a component spec against the
   in-memory double, then the component.
