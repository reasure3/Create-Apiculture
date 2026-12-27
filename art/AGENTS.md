# Project art workflow

- For block and item artwork, read [the project art reference](References/README.md) first when available. It records the current shapes, material IDs and visual checks. Check behavior against the implementation. See the [root guide](../AGENTS.md#repository-wide-rules) for optional local notes. Preserve the first draft's geometry during texture revisions.
- Use the repository [`$create-apiculture-pixel-art` skill](../.agents/skills/create-apiculture-pixel-art/SKILL.md) for art direction, texture production and review. Keep reusable techniques and checks in the skill, asset decisions in the art reference and version-specific feedback with the draft.
- Create each [draft](Drafts/README.md) in a new version folder. Compare the files and previews with the reference and requested changes. Recheck corrections and record the results in `review.md`.
- Stop at the draft for draft-only requests. For final artwork, copy only the selected version that passed review to [Approved](Approved/README.md). Update Designs only when publishing a selected design is requested. Keep art exploration separate from mod source, generated resources and publication.
