# opslab

A learning project: take one small app (a URL shortener in Spring Boot) and build up
everything around it, one stage at a time: containers, CI/CD, Kubernetes, observability,
system design, the cloud and security. AI (Claude Code) is used at every step.

The app stays small on purpose. **The infrastructure is the main subject.**

## Services

| Service | Port | What it does |
|---|---|---|
| `app/` (shortener) | 8080 | Creates short links and redirects. Also serves the **architecture page** at `/` |
| `analytics/` | 8081 | Receives clicks from the shortener; **dashboard** at `/` |
| Postgres | 5432 | One container, two separate databases: `shortener` and `analytics` |

Run everything: `docker compose up -d --build`, then open http://localhost:8080 and http://localhost:8081

## Run it (Stage 0)

```bash
docker compose up -d            # Postgres on localhost:5432
cd app && ./mvnw spring-boot:run

curl -s -XPOST localhost:8080/api/urls -H 'Content-Type: application/json' \
     -d '{"url":"https://example.com"}'
curl -i localhost:8080/<code>            # 302 redirect
curl -s localhost:8080/api/urls/<code>   # stats
curl -s localhost:8080/actuator/health
```

Tests use Testcontainers, so they start a real Postgres in Docker: `cd app && ./mvnw verify`

## Roadmap

Goal: learn DevOps step by step, and build a public portfolio project along the way.
Security, networking and AI are part of **every** step, not separate chapters.

| # | Step | You'll learn | Networking | Security |
|---|------|--------------|------------|----------|
| 1 | **App + Docker** ✅ | 12-factor config, health checks, DB migrations, multi-stage images | Ports, localhost, Docker networks | Input validation, non-root container |
| 2 | **Architecture page** | Explaining the system design visually. The diagram grows as we build | | |
| 3 | **GitHub + CI/CD** | GitHub Actions: test → build → scan → publish the image | | Dependency/image scanning, keeping secrets out of git |
| 4 | **Kubernetes (local)** | Several app copies, load balancer, probes, rolling updates | Private networks, Services, Ingress | RBAC, NetworkPolicies |
| 5 | **Monitoring & scaling** | Prometheus/Grafana, load testing, Redis cache, rate limiting | | Rate limiting against abuse |
| 6 | **Cloud** | Terraform, a managed DB, deploying to the cloud | DNS, HTTPS/TLS, firewalls | IAM least privilege, budget alerts |

## Using AI well

See `CLAUDE.md` for the working agreement. In short: the AI scaffolds and explains,
you **predict, break and verify**. Each stage ends with a write-up in your own words.
