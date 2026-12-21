# Create: Apiculture Agent Guide

## Project Overview

- This repository contains **Create: Apiculture**, a NeoForge mod for Minecraft 1.21.1.
- The mod is written primarily in Kotlin and targets Java 21.
- The mod ID is `createapiculture`, and the base package is `io.github.reasure3.createapiculture`.
- The project integrates with Create, Ponder, Flywheel, Registrate, Kotlin for Forge, JEI, and Jade.
- `gradle.properties` is the source of truth for the Minecraft, NeoForge, dependency, and mod versions.
- The Gradle build scripts use the Kotlin DSL: `build.gradle.kts` and `settings.gradle.kts`.

## Build Requirements

- JDK 21 is required.
- Always use the Gradle Wrapper.
- Keep machine-specific Java paths and environment configuration outside the repository.
- GitHub Actions configures Temurin JDK 21 independently of local developer settings.

## Gradle

- Always use the Gradle Wrapper from the repository root.
- Do not require or invoke a separately installed system Gradle.
- Prefer Gradle tasks over calling `java`, `javac`, or Kotlin compiler executables directly.
- The wrapper version is defined in `gradle/wrapper/gradle-wrapper.properties`.

Common commands:

```powershell
.\gradlew.bat compileKotlin
.\gradlew.bat test
.\gradlew.bat build
.\gradlew.bat runClient
.\gradlew.bat runServer
.\gradlew.bat runGameTestServer
.\gradlew.bat runData
```

- Use `compileKotlin` for a quick compilation check and `build` for normal handoff validation.
- Use `runData` after changing data generators, and review changes under `src/generated/resources`.
- Start long-running or interactive tasks such as `runClient` and `runServer` only when they are relevant to the requested validation.

## Repository Layout

- `src/main/kotlin`: Kotlin production sources.
- `src/main/resources`: handwritten resources and `META-INF/neoforge.mods.toml`.
- `src/generated/resources`: generated data resources that may be committed.
- `src/generated/**/.cache`: data-generator cache; never commit it.
- `run/`: local Minecraft run directories; never commit them.
- `build/`: Gradle output; never commit it.
- `repo/`: local Maven publication output; never commit it.
- `.private/`, `.private_docs/`, `.private_assets/`, `.private_scripts/`: local private material; never read, stage, or publish it unless the user explicitly places it in scope.
- `art/`: [art workspace](art/README.md). Share References and current Designs. Under Drafts and Approved, only the top-level README.md files belong in Git. Keep art/ out of published mod artifacts.

## Project art workflow

- For block and item artwork, read [the project art reference](art/References/README.md) first when available. It records the current shapes, material IDs and visual checks. Use the gameplay design notes for behavior when available. Preserve the first draft's geometry during texture revisions.
- Use the repository [`$create-apiculture-pixel-art` skill](.agents/skills/create-apiculture-pixel-art/SKILL.md) for art direction, texture production and review. Keep reusable techniques and checks in the skill, asset decisions in the art reference and version-specific feedback with the draft.
- For art production, the main agent coordinates the three project roles in `.codex/agents/`. Give `art-director` the user's scope and references, pass its brief to `illustrator`, then give `reviewer` the brief and actual draft files for independent inspection. Return the review and previews to `art-director` for a decision. Use only the relevant role for a standalone brief or review.
- Keep one writer per [draft](art/Drafts/README.md). Send concrete corrections to the illustrator and recheck the changed version. If roles are unavailable, follow the same instructions locally and disclose any missing independent review.
- The main agent records decisions and copies accepted final work to [Approved](art/Approved/README.md). Update Designs only when publishing a selected design is requested. Respect draft-only requests. Keep art exploration separate from mod source, generated resources and publication.

## Code and Resource Conventions

- Prefer Kotlin for new mod code unless a Java implementation is required by an API or existing architecture.
- Keep common code safe for dedicated servers; do not reference client-only Minecraft classes from common initialization paths.
- Use `CreateApiculture.ID` for the mod ID and `CreateApiculture.LOGGER` for project logging.
- Use the `createapiculture` namespace for resource locations and lowercase snake_case for registry and resource names.
- Keep registration, client setup, data generation, and compatibility integrations separated as the project grows.
- Do not change `mod_id`, the base package, the license, or supported Minecraft/Create version ranges without explicit user direction.
- Update localization entries together with user-visible content.
- Prefer generated resources when an established data generator exists; do not hand-edit a generated file without checking its generator.

## Dependency Conventions

- Keep reusable dependency versions in `gradle.properties` when practical.
- Preserve the existing explicit Create dependency layout: slim Create artifact plus Ponder, Flywheel, and Registrate.
- Optional compile-time integrations such as JEI and Jade should normally use `compileOnly` for their APIs and `localRuntime` for development testing.
- Development convenience mods belong in `localRuntime`; they must not become required dependencies in `neoforge.mods.toml` or published runtime dependencies.
- Modrinth Maven does not provide transitive dependencies. Declare required library mods explicitly.
- When a Modrinth project reuses a version number across loaders, use a loader and game-version filter such as `1.3.10-neoforge,1.21.1`.
- Do not upgrade Minecraft, NeoForge, Kotlin, Create, or integration dependencies as an unrelated cleanup.

## Validation Expectations

- Run the narrowest meaningful check while iterating, then run `build` before handing off changes that affect compiled code or resources.
- For gameplay or rendering changes, supplement the build with a relevant client, server, or GameTest run when practical.
- For data-generation changes, run `runData` and inspect the generated diff.
- Report any validation that could not be run and the concrete reason.
- Do not treat pre-existing warnings as caused by the current change without evidence.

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
- Do not create commits or push branches unless the user explicitly requests that action.
- Never create tags or publish a GitHub Release without explicit user authorization.
- Preserve unrelated user changes and stage only files that belong to the requested commit.

## Pull Requests and Releases

- Create and publish pull requests only on GitHub.
- Pull requests normally target `develop`; release and hotfix pull requests may target `main`.
- If a pull request template is added later, read and follow it before creating or drafting a PR.
- The `Build` workflow validates pushes and pull requests for `main` and `develop`.
- `mod_version` in `gradle.properties` determines the artifact and release version.
- Release tags use `v<mod_version>`, for example `v1.0.0`, and must point to a commit contained in `main`.
- The `Release` workflow builds the JAR and creates the GitHub Release from a matching `v*` tag.
- Do not manually publish a locally built JAR when the repository release workflow is the intended publication path.
