# Test architecture: rules for the tests themselves

Gates trust the tests. A test that touches I/O, depends on the clock, asserts nothing or is skipped can be
green while checking nothing, or red at random, and an agent "fixes" it by weakening it. These rules are
architecture tests over the test code: `architecture-tests/.../TestArchitectureTests.java` (`just arch`). They run in `just check` like the production
architecture tests; the change policy blocks edits to them (gate configuration).

| Rule | What is enforced |
|---|---|
| Mirror | `<module>/src/test/java/<package>/<Class>Tests.java` for `<module>/src/main/java/<package>/<Class>.java`; helper classes (fakes) contain no tests |
| Isolation | unit tests (domain, application): no imports of Spring, Testcontainers, Mockito, `java.net`, `java.sql`, `java.io.File`, `java.nio.file`, infrastructure, api: in-memory fakes only |
| Determinism | no `*.now()`, `Clock.system*()`, `System.currentTimeMillis/nanoTime`, `Thread.sleep`, `new Random()`, `Math.random`, `UUID.randomUUID`: use a fixed `Clock` (`MutableClock`) |
| Assertions | every `@Test`/`@ParameterizedTest` calls `assertThat`/`assert*`/`verify` |
| Naming | `condition_expectation` in lowerCamel (e.g. `unknownId_returnsNotFound`) |
| No skips | no `@Disabled*`, `@EnabledIf*`, `@Ignore`, `Assumptions` |
| Integration | every `*Tests` class in integration-tests is `@IntegrationTest` (real PostgreSQL); no H2, `@AutoConfigureTestDatabase`, `@MockitoBean`/`@MockBean` |

Unit tests are the fast inner loop: no database, network, file system, real clock or sleeps, only the
production code of the inner layers and in-memory fakes. Everything that needs I/O is an integration or e2e
test, with its own rules above. A rule that blocks a legitimate test is changed by a human (and becomes part
of this document), never bypassed in the test.
