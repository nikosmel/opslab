# ADR 0001: Use a URL shortener in Spring Boot as the learning vehicle

- Status: accepted
- Date: 2026-12-18

## Context
We need an app that's small enough not to distract from ops work, but that still raises real
system design questions.

## Decision
A URL shortener: write-light and read-heavy, so it naturally leads to caching, horizontal
scaling, rate limiting and unique ID generation. Java/Spring Boot because the owner knows it.
Postgres plus Flyway, because schema migrations matter a lot in deployments.

## Consequences
The domain is trivial, so most of the complexity will be in the infrastructure, which is the point.
Random 7-char codes are simple, but the check-then-insert race is accepted for now (revisit in Stage 5).
