package io.github.reasure3.createapiculture.content.hive

import io.github.reasure3.createapiculture.content.bee.StoredBee
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

class MechanicalBeehiveBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) :
    BlockEntity(type, pos, state) {
    private val bees = HiveBees()

    val capacity: Int
        get() = 3 * (1 + blockState.getValue(MechanicalBeehiveBlock.FRAMES))

    fun admitBees(candidates: List<StoredBee>): List<StoredBee> {
        val remaining = bees.admit(candidates, capacity)
        if (remaining.size < candidates.size) setChanged()
        return remaining
    }

    fun extractBee(): StoredBee? = bees.extract()?.also { setChanged() }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        bees.save(tag)
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        bees.load(tag)
    }
}
