# 0001: Layered Gradle modules with vertical slices, enforced by tests

## Status

Accepted (template default).

## Context

Most code will be written by AI agents. Rules must be checked mechanically, and a feature should be
readable in one place.

## Decision

- Gradle modules per layer (domain, application, infrastructure, api) so the compiler enforces direction.
- Vertical slices inside application/api (`features/<feature>/`), one file per use case.
- No Spring in domain/application; handlers registered by a component scan in the api module.
- JdbcClient + Flyway instead of JPA; `Result` for expected failures.
- ArchUnit, convention and API-standard tests in a dedicated module; javac `-Werror`, Error Prone, NullAway.

## Consequences

- More modules than a single Spring Boot project, but misplaced code fails the build or `just arch`.
- SQL is written by hand (reviewable, explicit); mapping code lives in the adapters.
