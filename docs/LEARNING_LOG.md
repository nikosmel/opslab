# Learning log

Write each entry **yourself** after a stage: what you built, what surprised you, what broke,
and one thing you could explain to a colleague now. (Ask the AI to quiz you, but don't let it write this.)

## Stage 0: App + foundations
- [ ] Run the app locally and exercise all 3 endpoints with curl
- [ ] Read `ShortUrlService` and explain the race condition noted there
- [ ] Break it: stop Postgres while the app runs. What does `/actuator/health` say?
- [ ] Break it: edit `V1__create_short_urls.sql` after it has run, then restart. Why does Flyway refuse?

## Stage 1: Containers (built by the Builder agent, verified by the orchestrator)
- [ ] Read `app/Dockerfile` top to bottom and explain each stage in your own words
- [ ] Break it: cache busting. Predict which layers rebuild after changing pom.xml vs. a .java file, then check
- [ ] Break it: set DB_URL to `localhost` in compose.yaml. Why does it fail inside a container?
- [ ] Break it: `docker compose stop postgres` while the app runs, then watch the health status

## Multi-agent exercise (2026-12-18)
- [ ] Compare the three agent briefs: what context did each one need, and why?
- [ ] Which agent made an assumption about another agent's work? How did the orchestrator catch it?
- [ ] One claim an agent made that was only partly right (see the security review notes)

## Microservices: analytics service
- [ ] Open both pages: http://localhost:8080 (architecture) and http://localhost:8081 (dashboard)
- [ ] Click a short link in your browser and watch it appear on the dashboard (refreshes every 10 s)
- [ ] Break it: `docker compose stop analytics`, click links, start it again. Compare the shortener's hits with the dashboard total. Why do they differ?
- [ ] Explain in your own words: why does analytics have its own database instead of reading the shortener's?

## Where I am (updated 2026-12-18)

**Roadmap:** step 1 (App + Docker) ✅ · step 2 (Architecture page + analytics service) ✅ ·
step 3 (GitHub + CI/CD): code is on GitHub, CI not set up yet.

**Current focus:** learning Docker in depth before moving on (going slow on purpose).

Docker topics:
- [x] Dockerfile: multi-stage build, layers and caching (decided: keep building inside Docker)
- [x] Ports: Spring listens, Docker publishes (`ports:` vs `EXPOSE`)
- [x] Images go everywhere, the Docker tools stay local
- [x] Two databases in one Postgres container (users, `REVOKE CONNECT`, `db-init/` runs only on an empty volume)
- [x] Containers are disposable (writable layer) + volumes (`down` keeps data, `down -v` deletes it)
- [x] Debugging: `ps` → `logs` → `exec` → `inspect` → `stats`
- [x] Incident #001 solved: hidden `compose.override.yaml` with a wrong DB password
- [ ] Push an image to GHCR by hand (skipped for now: CI will do it in step 3)
- [ ] **Next: restart policies** (containers restarting themselves after a crash)
- [ ] Resource limits (Java running out of memory, OOMKilled)
- [ ] Shutdown & signals (clean stop vs killed)
- [ ] Image security (scan with Trivy)

**Setting up on a new PC:** clone the repo, create a new SSH key for that PC, set the git name and
noreply email for the repo, install Docker + Java 17, add your user to the `docker` group, then
`docker compose up -d --build`.
