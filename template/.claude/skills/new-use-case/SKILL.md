---
name: new-use-case
description: Add a new API capability (use case + endpoint, possibly a new entity and migration) following this repo's layered architecture. Use when asked to add an endpoint, command, query or business rule.
---

# Adding a use case

1. **Plan first** for anything larger than one endpoint: create
   `docs/exec-plans/active/<topic>.md` from `docs/exec-plans/TEMPLATE.md`. Decide the HTTP contract
   (path, method, request/response, error codes, scope) before coding: it is public.
2. **Domain** (`domain/.../domain/<feature>/`): put the business rule in the aggregate (method returning
   `Result<T>`), add failures to `<Entity>Errors` with a stable `code`, raise a past-tense event record for
   changes other services care about. Only JDK types.
3. **Application** (`application/.../application/features/<feature>/<UseCase>.java`): copy an existing use
   case: `final class <UseCase> { record Command|Query; static final class Handler { handle(...) } }`.
   Writes go through `unitOfWork.inTransaction(...)`. New I/O needs a port (interface) here and an adapter
   in infrastructure. Handlers are registered automatically (no Spring annotations in application).
4. **Infrastructure**: adapters are `final` classes registered in `InfrastructureConfiguration`; SQL via
   `JdbcClient` with named parameters. Schema change: `just db-migration-add <name>` and write the SQL
   (expand/contract for existing data).
5. **Api** (`api/.../api/features/<feature>/`): one `<Feature>Controller`; `public record` `*Request` /
   `*Response` contracts (Bean Validation on the request); `@Operation(operationId = "VerbNoun", summary = ...)`,
   `@RequireScope(<Feature>Scopes.READ|WRITE)`, `@ApiResponse` for business errors (e.g. 409). Map results
   with `DomainErrorException.orThrow(...)`. Never return entities.
6. **Tests**: `application/src/test/.../<UseCase>Tests.java` (success + every error, with the
   `InMemory...` fake and `MutableClock`); `integration-tests/.../<Feature>ControllerTests.java` (status codes,
   problem details, persistence round trip). The architecture tests check both exist.
7. **Verify**: `just check` (format, Error Prone/NullAway, all tests incl. API standards on
   `docs/api/openapi.json`, coverage). Commit the regenerated `docs/api/openapi.json` with the change.
