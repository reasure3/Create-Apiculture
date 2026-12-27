package io.github.reasure3.createapiculture.content.hive

import com.mojang.serialization.Codec
import io.github.reasure3.createapiculture.content.bee.StoredBee
import io.github.reasure3.createapiculture.content.bee.admissionIssue
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps

internal class HiveBees {
    private val residents = ArrayDeque<StoredBee>()

    /** Select from the back, preserving the relative order of both groups. */
    fun admit(candidates: List<StoredBee>, capacity: Int): List<StoredBee> {
        val remaining = candidates.toMutableList()
        val selected = ArrayDeque<StoredBee>()
        for (index in remaining.indices.reversed()) {
            if (residents.size + selected.size >= capacity) break
            if (remaining[index].admissionIssue() != null) continue
            selected.addFirst(remaining.removeAt(index))
        }
        residents.addAll(selected)
        return remaining
    }

    fun extract(): StoredBee? = residents.removeLastOrNull()

    fun save(tag: CompoundTag) {
        tag.put("bees", CODEC.encodeStart(NbtOps.INSTANCE, residents).getOrThrow())
    }

    fun load(tag: CompoundTag) {
        residents.clear()
        val data = tag.get("bees") ?: return
        residents.addAll(CODEC.parse(NbtOps.INSTANCE, data).getOrThrow())
    }

    private companion object {
        val CODEC: Codec<List<StoredBee>> = StoredBee.CODEC.listOf()
    }
}
