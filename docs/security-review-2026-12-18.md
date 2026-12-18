# Security review: 2026-12-18 (Security reviewer agent, checked by the orchestrator)

Scope: app/src, pom.xml, compose.yaml. The review was read-only.

| # | Severity | Finding | Where | Fix | Stage |
|---|----------|---------|-------|-----|-------|
| 1 | Medium | Anyone can create links for phishing/spam, with no rate limit. Each redirect is also a DB write | ShortUrlController, ShortUrlService.resolve | Per-IP rate limit, body size cap, Safe Browsing check, reject own domain | 5, 7 |
| 2 | Medium (prod) | `/actuator/metrics` is public and leaks JVM, connection-pool and traffic data | application.properties | Separate `management.server.port`, expose only health publicly | 4, 7 |
| 3 | Medium (prod) | If DB_PASSWORD is unset, the app silently uses the default; the app DB user owns the schema | application.properties | No prod defaults (fail fast); separate migration user and runtime user | 3, 7 |
| 4 | Low | The regex `^https?://.+` accepts `http://a b`, which saves but returns a 500 on every redirect | ShortUrlController | Parse with `java.net.URI` on create, require a host, normalise | 2 (add a test) |
| 5 | Low | Duplicate-code collision gives a 500; the retry loop never catches the unique-constraint violation | ShortUrlService.shorten | Insert, catch the violation, retry (or `ON CONFLICT DO NOTHING`) | 5 |
| 6 | Low | Hot-row UPDATE on every redirect; default pool settings and no statement timeout | ShortUrlService.resolve | Count hits asynchronously (batched or Redis); set timeouts | 5 |

Checked and found OK: SQL injection, header injection via Location (CR/LF can't get through), stack trace leaks,
code enumeration (62^7 codes with SecureRandom), SSRF (the server never fetches the target).

Orchestrator note: #4 confirmed by reading the code. For #5, the 500 is real but the agent's stated cause
(rollback-only) is secondary; the loop simply never catches the exception.

**Reviewer's method:** list every way into the app → follow each untrusted input from where it enters to where
it ends up → at each step ask "what passes this check but breaks the next?" → ask what the legitimate feature
lets someone do at scale → check what happens when config is missing or left at defaults → check behaviour
under concurrent requests and load → note what already works.
