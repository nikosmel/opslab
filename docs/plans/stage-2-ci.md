# Stage 2 plan: CI/CD with GitHub Actions (Architect agent, 2026-12-18)

## Pipeline
```
 PR / push main / tag v*.*.* / manual
 ┌──────┐   ┌─────────────────┐
 │ test │   │ dependency-scan │   in parallel, contents:read
 └──┬───┘   └───────┬─────────┘
    └──────┬────────┘
       ┌───▼───┐
       │ image │   buildx load + trivy image scan; runs on PRs, never pushes
       └───┬───┘
       ┌───▼─────┐
       │ publish │   push events only; the ONLY job with packages:write → GHCR
       └─────────┘
```

## Decisions
- **Runner:** `ubuntu-24.04`, not `ubuntu-latest` (the no-`latest` rule).
- **Caching:** setup-java `cache: maven` (cache-dependency-path app/pom.xml); buildx `type=gha,mode=max`.
- **Tags:** `sha-<7>` on main, `X.Y.Z` + `X.Y` on semver tags, never `latest` (`flavor: latest=false`). Stage 3 deploys by digest.
- **Trivy:** fail on HIGH,CRITICAL with `ignore-unfixed: true`. Exceptions go in `.trivyignore` with a reason and a review date. Pin the trivy binary version.
- **Token permissions:** top-level `permissions: {}`; each job opts in.
- **Actions pinning:** pin actions to a full commit SHA with a `# vX.Y.Z` comment, and let Dependabot bump them (tj-actions tag hijack, March 2025). Resolve the SHAs from the GitHub API, never from memory.
- **Dependabot:** maven (/app), docker (/app), github-actions (/), weekly, grouped.
- **Untrusted PRs:** use `pull_request` only, never `pull_request_target`; `persist-credentials: false`; require approval for outside contributors.
- **Branch protection:** ruleset on main requiring a PR (0 approvals), with required checks test / dependency-scan / image. Block force pushes. Empty bypass list. Add a tag ruleset for `v*`.

## Files to create
`.github/workflows/ci.yml`, `.github/dependabot.yml`, `.trivyignore`, `docs/adr/0002-ci-pipeline.md`

## Open questions (owner)
1. GitHub account and repo: public (unlimited minutes, free security features) or private?
2. GHCR package public (simplest for k3d) or private (needs imagePullSecret)?
3. Is the Trivy threshold OK? Upload SARIF to the Security tab?
4. Releases: manual `git tag`, or release-please later? Should pom.xml's version track the tag?

## Break-it exercises
1. Push a PR with a failing test: predict which jobs run or skip, and check that merge is blocked.
2. Add `jackson-databind:2.9.8` and watch dependency-scan fail. Then discuss why adding it to `.trivyignore` is dangerous.
3. Let `publish` run on PRs and see the 403 from a fork. Repin an action to `@main` and ask what you're now trusting. Bonus: commit a fake `AKIA...` key.
