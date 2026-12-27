package io.github.reasure3.createapiculture.content.hive

import com.mojang.serialization.Codec
import io.github.reasure3.createapiculture.content.bee.StoredBee
import io.github.reasure3.createapiculture.content.bee.admissionIssue
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps

internal class HiveBees {
    private val residents = ArrayDeque<StoredBee>()
    val size: Int get() = residents.size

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

    fun snapshot(): List<StoredBee> = residents.toList()

    fun restore(bees: List<StoredBee>) {
        residents.clear()
        residents.addAll(bees)
    }

    fun save(tag: CompoundTag) {
        tag.put(TAG, CODEC.encodeStart(NbtOps.INSTANCE, residents).getOrThrow())
    }

    fun load(tag: CompoundTag) {
        val data = tag.get(TAG)
        restore(if (data == null) emptyList() else CODEC.parse(NbtOps.INSTANCE, data).getOrThrow())
    }

    companion object {
        const val TAG = "bees"
        private val CODEC: Codec<List<StoredBee>> = StoredBee.CODEC.listOf()
    }
}
