# Source conventions

## Code and Resource Conventions

- Prefer Kotlin for new mod code unless a Java implementation is required by an API or existing architecture.
- Keep common code safe for dedicated servers; do not reference client-only Minecraft classes from common initialization paths.
- Use `CreateApiculture.ID` for the mod ID and `CreateApiculture.LOGGER` for project logging.
- Use the `createapiculture` namespace for resource locations and lowercase snake_case for registry and resource names.
- Keep registration, client setup, data generation, and compatibility integrations separated as the project grows.
- Do not change `mod_id`, the base package, the license, or supported Minecraft/Create version ranges without explicit user direction.
- Update localization entries together with user-visible content.
- Prefer generated resources when an established data generator exists; do not hand-edit a generated file without checking its generator.

Follow the [development guide](../docs/development.md) for data generation and validation.
