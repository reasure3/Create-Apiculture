package io.github.reasure3.createapiculture.registry

import com.tterrag.registrate.util.entry.BlockEntry
import io.github.reasure3.createapiculture.CreateApiculture.Companion.REGISTRATE
import io.github.reasure3.createapiculture.content.hive.MechanicalBeehiveBlock
import io.github.reasure3.createapiculture.datagen.MechanicalBeehiveModels
import net.minecraft.core.component.DataComponents
import net.minecraft.tags.BlockTags
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction

object ModBlocks {
    val MECHANICAL_BEEHIVE: BlockEntry<MechanicalBeehiveBlock> =
        REGISTRATE.block("mechanical_beehive", ::MechanicalBeehiveBlock)
            .initialProperties { Blocks.BEEHIVE }
            .tag(BlockTags.MINEABLE_WITH_AXE)
            .loot { loot, block ->
                val contents = CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                    .include(ModDataComponents.STORED_BEES.get())
                    .include(DataComponents.BLOCK_STATE)
                loot.add(block, loot.createSingleItemTable(block).apply(contents))
            }
            .blockstate { context, provider -> MechanicalBeehiveModels.generate(context.get(), provider) }
            .item().model { context, provider ->
                provider.withExistingParent(context.name, provider.modLoc("block/${context.name}/off_0_0"))
            }.build()
            .register()

    fun register() {
        REGISTRATE.addRawLang(MechanicalBeehiveBlock.BEES_TOOLTIP, "Bees: %s / %s")
        REGISTRATE.addRawLang(MechanicalBeehiveBlock.FRAMES_TOOLTIP, "Bee Frames: %s / %s")
        REGISTRATE.addRawLang(MechanicalBeehiveBlock.MOVE_BEES, "Bees to move before removing a frame: %s")
    }
}
