# Branches and releases

## Git Workflow

- Follow a lightweight GitFlow model.
- `main` contains stable, release-ready code.
- `develop` is the integration branch for ongoing development.
- Create normal work branches from `develop`:
  - `feature/<topic>` for features.
  - `fix/<topic>` for non-release fixes.
  - `chore/<topic>` for build and maintenance work.
- Use `release/<version>` when preparing a release and `hotfix/<topic>` for urgent fixes based on `main`.
- Merge released and hotfixed changes back into `develop`.
- Use concise English Conventional Commit subjects. Common prefixes include `feat:`, `fix:`, `refactor:`, `perf:`, `docs:`, `test:`, `build:`, and `chore:`.

## Pull Requests and Releases

- Create and publish pull requests only on GitHub.
- Target `develop` for integration. Only `develop` in this repository can open a PR to `main` that passes the [source check](../.github/workflows/main-pr-source.yml).
- If a pull request template is added later, read and follow it before creating or drafting a PR.
- The `Build` workflow validates pushes and pull requests for `main` and `develop`.
- `mod_version` in `gradle.properties` determines the artifact and release version.
- Release tags use `v<mod_version>`, for example `v1.0.0`, and must point to a commit contained in `main`.
- Check for a release workflow before tagging. The repository currently has no automated release workflow.
- Do not manually publish a locally built JAR when the repository release workflow is the intended publication path.
