# Quality gates

| Layer | When | What | Where |
|---|---|---|---|
| L0 | after each agent edit | Spotless on the edited `.java` file | `.claude/hooks/format-file.sh` |
| L1 | agent stops / git push | `just check-fast` (format, compile with Error Prone + NullAway, unit + architecture tests); pre-commit: Spotless, gitleaks | Stop hook, `lefthook.yml` |
| L2 | every PR | `just check` (+ integration tests, coverage, contract drift), wrapper validation, oasdiff breaking changes, image build + smoke + SBOM + Grype, gitleaks, osv-scanner, zizmor, actionlint, hadolint, Opengrep, CodeQL | `.github/workflows/ci.yml`, `security.yml` |
| L3 | weekly / manual | security scans on schedule, PIT mutation testing, Renovate (3-day cooldown) | `security.yml`, `mutation.yml`, `renovate.json` |
| System | system wrapper repo | contract tests against consumers, composed e2e, DAST (ZAP API scan) on the ephemeral environment | system repo |

## What each tool guards

| Concern | Tool | Config | Fails on |
|---|---|---|---|
| Dependency direction between layers | Gradle module dependencies | `*/build.gradle.kts` | build |
| Layers vs frameworks, feature isolation, cycles | ArchUnit | `architecture-tests/.../LayerTests.java` | `just arch` |
| Use case shape, aggregates, events, ports/adapters, scopes, tests per use case/controller | ArchUnit + file checks | `ConventionTests.java`, `TestCoverageConventionTests.java` | `just arch` |
| Forbidden APIs (clock, random UUIDs, sleep, System.out, Date, RestTemplate, Statement) | ArchUnit | `BannedApiTests.java` | `just arch` |
| HTTP API standards | JUnit on `docs/api/openapi.json` | `ApiStandardsTests.java`, [api-standards.md](api-standards.md) | `just arch` |
| API backward compatibility | oasdiff vs base branch; committed contract drift | `ci.yml`, `just contract-check` | PR |
| Correctness, null safety | javac `-Xlint:all -Werror`, Error Prone, NullAway (JSpecify) | `build-logic/` | `just build` |
| Formatting, import order | Spotless + palantir-java-format | `build-logic/` | `just fmt-check` |
| Behaviour | JUnit 5 unit tests (fakes, `MutableClock`) | `domain/`, `application/` tests | `just test-unit` |
| HTTP + database | Spring Boot test + MockMvc + Testcontainers PostgreSQL | `integration-tests/` | `just test-integration` |
| Coverage (line 80%, branch 75%) | JaCoCo aggregation | `coverage/build.gradle.kts` | `just check` |
| Test strength | PIT | `just mutation` | weekly |
| Authorization per endpoint | `@RequireScope` + ArchUnit + `ApiStandardsTests` + integration test (403) | `api/.../hosting/` | `just arch` |

## Security

| Kind | Tool | When |
|---|---|---|
| Secrets | gitleaks | commit (if installed), PR |
| Dependencies (SCA) | osv-scanner, Grype (image SBOM from Syft) | PR, weekly |
| SAST | Opengrep (community Java rules + `.opengrep/*.yml`), CodeQL (needs GHAS on private repos) | PR |
| CI / container config | zizmor, actionlint, hadolint, Gradle wrapper validation | PR |
| Runtime hardening | distroless non-root image, auth required by default, problem details without internals | image job, integration tests |

## Enforcement

CI only reports until GitHub blocks the merge. Once per repository a repo admin runs `just protect`
(`scripts/protect-github.sh`): a ruleset on the default branch with pull requests only, every pull request
check from `.github/workflows` required on the latest commit, no force-push or deletion and no bypass, plus
the `approved:<kind>` labels. Re-run it after adding or renaming a workflow job. `just protect 1` also
requires one approving review (use it as soon as a second person reviews). Rulesets on private repositories
need GitHub Pro or Team; without them the gates are advisory and only the local hooks below hold.

Locally, the agent cannot commit, push or merge on the default branch (PreToolUse hook
`.claude/hooks/protect-branch.sh`, `gh pr merge` denied) and lefthook refuses a push to main
(`scripts/check-push-target.sh`; creating the branch in a new repository is allowed).

## Agent harness

Gates against "fake green" (edited/skipped tests, suppressions, gate changes, new dependencies, oversized
changes, tests that never failed, flaky tests, endless fix loops): [agent-harness.md](agent-harness.md). Material for the human reviewer
(review pack, PR description, visual QA): [change-review.md](change-review.md). Rules for the
test code itself (isolation, determinism, assertions): [test-architecture.md](test-architecture.md).
