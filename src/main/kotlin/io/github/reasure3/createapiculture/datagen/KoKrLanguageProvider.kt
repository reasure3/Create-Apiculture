package io.github.reasure3.createapiculture.datagen

import io.github.reasure3.createapiculture.CreateApiculture
import io.github.reasure3.createapiculture.registry.ModBlocks
import io.github.reasure3.createapiculture.registry.ModCreativeTabs
import io.github.reasure3.createapiculture.registry.ModItems
import net.minecraft.data.PackOutput
import net.neoforged.neoforge.common.data.LanguageProvider
import net.neoforged.neoforge.data.event.GatherDataEvent

class KoKrLanguageProvider(output: PackOutput) : LanguageProvider(output, CreateApiculture.ID, "ko_kr") {
    override fun addTranslations() {
        add(ModCreativeTabs.TITLE, "Create: Apiculture")
        add(ModItems.BEE_FRAME.get(), "벌집틀")
        add(ModBlocks.MECHANICAL_BEEHIVE.get(), "기계식 벌통")
    }

    companion object {
        fun gather(event: GatherDataEvent) {
            event.generator.addProvider(event.includeClient(), KoKrLanguageProvider(event.generator.packOutput))
        }
    }
}
