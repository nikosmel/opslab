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
