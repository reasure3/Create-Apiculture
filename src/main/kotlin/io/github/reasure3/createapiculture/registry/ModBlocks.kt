package io.github.reasure3.createapiculture.registry

import com.tterrag.registrate.util.entry.BlockEntry
import io.github.reasure3.createapiculture.CreateApiculture.Companion.REGISTRATE
import io.github.reasure3.createapiculture.content.hive.MechanicalBeehiveBlock
import io.github.reasure3.createapiculture.datagen.MechanicalBeehiveModels
import net.minecraft.tags.BlockTags
import net.minecraft.world.level.block.Blocks

object ModBlocks {
    val MECHANICAL_BEEHIVE: BlockEntry<MechanicalBeehiveBlock> =
        REGISTRATE.block("mechanical_beehive", ::MechanicalBeehiveBlock)
            .initialProperties { Blocks.BEEHIVE }
            .tag(BlockTags.MINEABLE_WITH_AXE)
            .blockstate { context, provider -> MechanicalBeehiveModels.generate(context.get(), provider) }
            .item().model { context, provider ->
                provider.withExistingParent(context.name, provider.modLoc("block/${context.name}/off_0_0"))
            }.build()
            .register()

    fun register() = Unit
}
