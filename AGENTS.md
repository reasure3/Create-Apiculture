# Create: Apiculture Agent Guide

Create: Apiculture is a Kotlin NeoForge mod for Minecraft 1.21.1. Check [gradle.properties](gradle.properties) for versions and the mod ID.

## Before starting

Read the guides that apply to the task, including work started from the repository root.

| Task | Guide |
| --- | --- |
| Build, dependencies, data generation or validation | [Development](docs/development.md) |
| Mod code and resources | [Source conventions](src/AGENTS.md) |
| Gameplay behavior | Check the implementation and the optional local notes below. |
| Block or item artwork | [Art workflow](art/AGENTS.md) |
| Branches, commits, pull requests or releases | [Git workflow](docs/git-workflow.md) |

## Repository-wide rules

- Use JDK 21 and the Gradle Wrapper from the repository root. Keep machine-specific paths outside the repository.
- Run `build` before handing off compiled code or resource changes. Report skipped checks and why.
- `.private/`, `.private_docs/`, `.private_assets/`, `.private_scripts/`: local private material; never read, stage, or publish it unless the user explicitly places it in scope.
- For relevant tasks only, you may read `.private_docs/apiculture-design.ko.md` for gameplay and `.private_docs/mechanical-beehive-art.ko.md` for hive artwork if present. This exception permits reading only these two files. Keep both out of Git. If absent, use the source and public art guides.
- `art/`: [art workspace](art/README.md). Share References and current Designs. Under Drafts and Approved, only the top-level README.md files belong in Git. Keep art/ out of published mod artifacts.
- Create normal work branches from `develop`.
- Do not create commits or push branches unless the user explicitly requests that action.
- Never create tags or publish a GitHub Release without explicit user authorization.
- Preserve unrelated user changes and stage only files that belong to the requested commit.
- Do not create or publish pull requests without an explicit user request.
