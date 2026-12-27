package io.github.reasure3.createapiculture.content.hive

import io.github.reasure3.createapiculture.content.bee.StoredBee
import io.github.reasure3.createapiculture.registry.ModDataComponents
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.component.DataComponentMap
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.component.BlockItemStateProperties
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

class MechanicalBeehiveBlockEntity(type: BlockEntityType<*>, pos: BlockPos, state: BlockState) :
    BlockEntity(type, pos, state) {
    private val bees = HiveBees()
    val beeCount: Int get() = bees.size

    val capacity: Int
        get() = MechanicalBeehiveBlock.capacityFor(blockState.getValue(MechanicalBeehiveBlock.FRAMES))

    fun admitBees(candidates: List<StoredBee>): List<StoredBee> {
        val remaining = bees.admit(candidates, capacity)
        if (remaining.size < candidates.size) setChanged()
        return remaining
    }

    fun extractBee(): StoredBee? = bees.extract()?.also { setChanged() }

    /** Exports resident bees and the frame count as item components when the hive is dropped or copied. */
    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        super.collectImplicitComponents(components)
        val residents = bees.snapshot()
        if (residents.isNotEmpty()) components.set(ModDataComponents.STORED_BEES.get(), residents)

        val frames = blockState.getValue(MechanicalBeehiveBlock.FRAMES)
        if (frames > 0) {
            val state = BlockItemStateProperties.EMPTY.with(MechanicalBeehiveBlock.FRAMES, frames)
            components.set(DataComponents.BLOCK_STATE, state)
        }
    }

    /** Restores resident bees from the item's components when the hive is placed. */
    override fun applyImplicitComponents(componentInput: DataComponentInput) {
        super.applyImplicitComponents(componentInput)

        // Ignore the return value because BlockItem already applied the frame count during placement.
        // The lookup marks BLOCK_STATE as consumed so the block entity won't retain a stale copy.
        componentInput.get(DataComponents.BLOCK_STATE)
        bees.restore(componentInput.getOrDefault(ModDataComponents.STORED_BEES.get(), emptyList()))
    }

    // saveToItem and Ctrl + pick block copy both NBT and components.
    // Remove the NBT copy so the item stores bees only in STORED_BEES.
    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun removeComponentsFromTag(tag: CompoundTag) {
        super.removeComponentsFromTag(tag)
        tag.remove(HiveBees.TAG)
    }

    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        bees.save(tag)
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        bees.load(tag)
    }
}
