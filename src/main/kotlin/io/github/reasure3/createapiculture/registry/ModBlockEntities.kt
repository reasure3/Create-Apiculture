package io.github.reasure3.createapiculture.registry

import com.tterrag.registrate.util.entry.BlockEntityEntry
import io.github.reasure3.createapiculture.CreateApiculture.Companion.REGISTRATE
import io.github.reasure3.createapiculture.content.hive.MechanicalBeehiveBlockEntity

object ModBlockEntities {
    val MECHANICAL_BEEHIVE: BlockEntityEntry<MechanicalBeehiveBlockEntity> =
        REGISTRATE.blockEntity("mechanical_beehive", ::MechanicalBeehiveBlockEntity)
            .validBlock(ModBlocks.MECHANICAL_BEEHIVE)
            .register()

    fun register() = Unit
}
