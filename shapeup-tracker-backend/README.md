# Shape Up Tracker – Backend

Quarkus + hexagonal architecture (`domain` → `application` → `framework/adapters`).

## Contract first

The API contract is `src/main/openapi/openapi.yaml`. It is the single source of truth.

1. Edit `openapi.yaml`.
2. Run `./mvnw generate-sources`. This generates the JAX-RS interface (`...rest.api`) and DTOs (`...rest.model`) into `target/generated-sources/openapi`. Nothing generated is committed.
3. Implement the new or changed method in the controller (`...rest.project.ProjectController`). It maps to the use case and never contains business rules.

If the contract and the controller disagree, the build fails. The same file is served at `/q/openapi` and in Swagger UI at `/q/swagger-ui`. Do not add OpenAPI annotations to the code.

Validation limits are stated in both the contract and the domain (`Project`). `OpenApiContractTest` fails if they drift apart.

## Running

```shell
./mvnw quarkus:dev      # needs DB_USERNAME and DB_PASSWORD; HTTP port 8090 in dev
./mvnw verify           # tests use Dev Services (Docker required)
```

## Tests

- `domain` and `application/services` have plain unit tests (no Docker, fast). Quick loop: `./mvnw test -Dtest='*ServiceTest,ProjectTest,TaskTest,UseCaseTest'`.
- Controllers and persistence are tested end to end with `@QuarkusTest` against Dev Services PostgreSQL.

## CORS

Enabled for `http://localhost:4200` in dev. In prod, set `CORS_ORIGINS` (comma-separated).
