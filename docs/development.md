# Development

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

- Use `compileKotlin` for a quick compilation check.
- Start long-running or interactive tasks such as `runClient` and `runServer` only when they are relevant to the requested validation.

## Repository Layout

- `src/main/kotlin`: Kotlin production sources.
- `src/main/resources`: handwritten resources and `META-INF/neoforge.mods.toml`.
- `src/generated/resources`: generated data resources that may be committed.
- `src/generated/**/.cache`: data-generator cache; never commit it.
- `run/`: local Minecraft run directories; never commit them.
- `build/`: Gradle output; never commit it.
- `repo/`: local Maven publication output; never commit it.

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
