# Bee transfer order

Wild catches take priority over bees retrieved from a Mechanical Beehive. Within a batch, bees keep their relative order when they enter a hive. These rules let players release an accidental catch immediately and move a group between hives without reversing it.

## Which bee moves next?

Read each list from left to right. The rightmost bee leaves first (last in, first out, or LIFO, for wild catches). The catcher stores only the ordered list. It does not track where a bee came from.

| Action | Order | Why |
| --- | --- | --- |
| Catch a wild bee | Append to the right of the catcher. | The player can undo the latest catch with one release. |
| Release a bee | Take the rightmost bee from the catcher. | Retrieving bees from a hive leaves the next wild catch to release unchanged. |
| Admit bees | Scan the catcher from right to left, skipping ineligible bees until all vacancies are filled. Append the selected bees to the hive in their original left-to-right order. | The highest-priority eligible bee is the first one the player can take back. Bees left in the catcher keep their order. |
| Retrieve a bee | Take the rightmost bee from the hive and insert it at the **left** of the catcher. | Repeated retrievals rebuild the group's original order and keep wild catches on the right. |

## Examples

**Moving a whole group.** Admit `[A, B, C]` into an empty hive. The hive holds `[A, B, C]`. Retrieve C, then B, then A into an empty catcher. It goes from `[C]` to `[B, C]` to `[A, B, C]`. Releasing a bee now releases C.

**Only two vacancies.** With `[A, B, C]` in the catcher and `[X]` in a three-bee hive, select C and B. The hive becomes `[X, B, C]` and the catcher keeps `[A]`. Retrieving C gives `[C, A]`, so A is still next for release. A partial transfer can change the overall order even when every bee is eventually returned.

**An ineligible bee.** With `[A, B, C]`, one vacancy and a baby bee C, the hive takes B. The catcher keeps `[A, C]`. The player can release C immediately.
