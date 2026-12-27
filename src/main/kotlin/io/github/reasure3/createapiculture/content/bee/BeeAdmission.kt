package io.github.reasure3.createapiculture.content.bee

import net.minecraft.nbt.Tag

enum class BeeAdmissionIssue {
    BABY, STUNG, DEAD;

    val translationKey = "item.createapiculture.bee_catcher.ineligible.${name.lowercase()}"
}

// Report one reason per bee so the tooltip never counts the same bee twice.
fun StoredBee.admissionIssue(): BeeAdmissionIssue? {
    val tag = entityData.copyTag()
    return when {
        tag.contains("Health", Tag.TAG_ANY_NUMERIC.toInt()) && tag.getFloat("Health") <= 0f -> BeeAdmissionIssue.DEAD
        tag.getBoolean("HasStung") -> BeeAdmissionIssue.STUNG
        tag.getInt("Age") < 0 -> BeeAdmissionIssue.BABY
        else -> null
    }
}
