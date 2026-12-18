# opslab: working agreement for AI assistants

This is a **learning project**. The owner is an experienced developer (Java) who is new to
ops, infrastructure, cloud and security. The goal is understanding, not just a working result.

## How to work here
- Mode is "build together": scaffold each stage, but explain **why** for each non-obvious
  choice (in comments or the chat), and point out the trade-offs and the alternatives you rejected.
- After building something, suggest 1–3 **break-it exercises** (e.g. "kill the DB container
  and watch the readiness probe") so the owner learns by seeing what fails.
- Flag security concerns proactively, even outside the current stage's scope.
- Prefer boring, widely used tools (what the owner would meet at a job) over clever ones.
- Pin versions. Never use `latest` tags.
- Don't create cloud resources that cost money without saying so explicitly first.
- Record significant decisions as ADRs in `docs/adr/` (template: `docs/adr/0000-template.md`).

## Layout
- `app/`: Spring Boot 4 URL shortener (Java 17, Maven wrapper, Postgres, Flyway)
- `analytics/`: second microservice (click analytics + dashboard), same stack, port 8081
- `db-init/`: Postgres init scripts (creates the analytics DB/user on a fresh volume)
- `compose.yaml`: local dependencies
- The architecture page (`app/src/main/resources/static/index.html`) must be updated whenever a part is built
- `docs/`: learning log and ADRs
- Later stages add `deploy/` (k8s), `infra/` (terraform) and `.github/workflows/`

## Commands
- Tests: `cd app && ./mvnw verify` and `cd analytics && ./mvnw verify` (needs Docker running, for Testcontainers)
- Run: `docker compose up -d && cd app && ./mvnw spring-boot:run`
