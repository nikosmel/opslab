# syntax=docker/dockerfile:1
# ^ Opt in to the modern BuildKit Dockerfile syntax (needed for the RUN --mount cache below).

# =============================================================================
# Stage 1: "build". Has the full JDK + Maven. Big, but it is thrown away:
# nothing from this stage ships unless we explicitly COPY it into stage 2.
# =============================================================================
# Pinned to an exact JDK patch AND Alpine release, so a rebuild next month gives
# the same toolchain. "17-jdk" or "latest" would silently change under you.
FROM eclipse-temurin:17.0.21.1_2-jdk-alpine-3.24 AS build
WORKDIR /workspace

# --- Dependency layer -------------------------------------------------------
# Docker caches each instruction as a layer and reuses it if its inputs did not
# change. Dependencies change rarely; source code changes on every commit.
# So copy ONLY the files that decide the dependencies first...
COPY mvnw pom.xml ./
COPY .mvn .mvn
# ...and download everything. This layer is rebuilt only when pom.xml or the
# wrapper changes, so a code-only change skips minutes of downloading.
# --mount=type=cache keeps ~/.m2 between builds on this machine as a bonus
# (it is NOT part of the image, so it does not bloat it).
# Note: dependency:go-offline is "best effort": a few plugins are still fetched
# lazily in the package step. That is fine; the cache mount covers them.
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -q dependency:go-offline

# --- Application layer ------------------------------------------------------
COPY src src
# -DskipTests: tests need Docker (Testcontainers) and do not belong inside an
# image build. They run in CI as a separate step before the image is built (Stage 2).
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -q package -DskipTests \
 && cp target/*.jar app.jar

# Split the fat jar into layers (dependencies / loader / snapshot deps / our code),
# using Spring Boot's own tool. Each becomes a separate image layer in stage 2,
# so pushing a new version only uploads the small "application" layer (KBs),
# not the ~60 MB of libraries that did not change.
RUN java -Djarmode=tools -jar app.jar extract --layers --destination extracted

# =============================================================================
# Stage 2: "runtime". Only a JRE (no compiler, no Maven, no source code).
# Smaller image = faster pulls and fewer packages for an attacker to abuse
# or for a scanner (Trivy, Stage 2) to flag.
# =============================================================================
FROM eclipse-temurin:17.0.21.1_2-jre-alpine-3.24

# Containers run as root by default. If someone exploits the app, root in the
# container is one kernel bug away from root on the host. A dedicated user with
# no password, no shell login and no home-dir privileges limits the damage.
# A fixed numeric UID (10001) lets Kubernetes verify "runAsNonRoot" later (Stage 3)
# and avoids clashing with real users on the host (those usually start at 1000).
RUN addgroup -S -g 10001 app && adduser -S -u 10001 -G app -H -s /sbin/nologin app

WORKDIR /app

# One COPY per layer, ordered from "changes least" to "changes most".
# Docker can reuse every layer above the first one that changed.
# --chown is not needed: the files only have to be readable, and the app user
# should NOT be able to modify its own code.
COPY --from=build /workspace/extracted/dependencies/ ./
COPY --from=build /workspace/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/extracted/application/ ./

# Switch user AFTER the steps that need root (adduser, COPY) and before running.
# Use the numeric id, so tools can tell it is non-root without looking up /etc/passwd.
USER 10001:10001

# Documentation only: EXPOSE does not publish the port. compose.yaml's "ports:" does.
EXPOSE 8081

# Alpine ships BusyBox wget, so we can health-check without installing curl.
# We hit the readiness probe (enabled in application.properties): "UP" means the
# app has started AND can serve traffic, so Compose's "healthy" status is meaningful.
# --start-period gives the JVM time to boot before failures count.
HEALTHCHECK --interval=10s --timeout=3s --start-period=40s --retries=3 \
  CMD wget -qO- http://localhost:8081/actuator/health/readiness || exit 1

# Exec form (JSON array), not shell form: java becomes PID 1 and receives
# SIGTERM directly on "docker stop", so Spring can shut down gracefully.
# MaxRAMPercentage: size the heap from the CONTAINER's memory limit, not the host's.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
