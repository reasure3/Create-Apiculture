package io.github.reasure3.createapiculture.datagen

import io.github.reasure3.createapiculture.CreateApiculture
import io.github.reasure3.createapiculture.content.bee.BeeAdmissionIssue
import io.github.reasure3.createapiculture.content.bee.BeeCatcherItem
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
        add(ModItems.BEE_CATCHER.get(), "벌 포획통")
        add(BeeCatcherItem.COUNT, "%s / %s마리")
        add(BeeCatcherItem.INELIGIBLE, "입주 불가: %s마리")
        add(BeeAdmissionIssue.BABY.translationKey, " - 아기 × %s")
        add(BeeAdmissionIssue.STUNG.translationKey, " - 죽어가는 중 × %s")
        add(BeeAdmissionIssue.DEAD.translationKey, " - 사망 × %s")
        add(BeeCatcherItem.CAPTURE, "벌을 우클릭해 포획합니다.")
        add(BeeCatcherItem.RELEASE, "Shift + 블록 우클릭으로 한 마리씩 풀어 줍니다.")
        add(ModBlocks.MECHANICAL_BEEHIVE.get(), "기계식 벌통")
    }

    companion object {
        fun gather(event: GatherDataEvent) {
            event.generator.addProvider(event.includeClient(), KoKrLanguageProvider(event.generator.packOutput))
        }
    }
}
