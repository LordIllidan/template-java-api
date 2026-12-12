# template-java-api

Copier template: Spring Boot 4.2 (Java 25) service API, built for AI-agent-driven development (deterministic quality gates,
architecture tests, agent guide). Part of [agentic-templates](https://github.com/LordIllidan/agentic-templates).

```sh
copier copy --trust gh:LordIllidan/template-java-api ./my-repo
copier update --trust          # inside a generated repo
```

The template is verified by rendering it and running the generated repo's `just check`
(`scripts/test-*-template.sh` in agentic-templates).
