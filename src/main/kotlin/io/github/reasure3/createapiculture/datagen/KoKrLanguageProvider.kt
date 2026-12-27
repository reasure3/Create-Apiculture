package io.github.reasure3.createapiculture.datagen

import io.github.reasure3.createapiculture.CreateApiculture
import io.github.reasure3.createapiculture.content.bee.BeeAdmissionIssue
import io.github.reasure3.createapiculture.content.bee.BeeCatcherItem
import io.github.reasure3.createapiculture.content.hive.MechanicalBeehiveBlock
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
        add(BeeCatcherItem.CAPTURE, "벌을 우클릭해 포획하고 기계식 벌통을 우클릭해 입주시킵니다.")
        add(BeeCatcherItem.TRANSFER, "기계식 벌통을 Shift + 우클릭해 한 마리씩 꺼냅니다.")
        add(BeeCatcherItem.RELEASE, "다른 블록을 Shift + 우클릭해 한 마리씩 풀어 줍니다.")
        add(ModBlocks.MECHANICAL_BEEHIVE.get(), "기계식 벌통")
        add(MechanicalBeehiveBlock.BEES_TOOLTIP, "벌 : %s / %s마리")
        add(MechanicalBeehiveBlock.FRAMES_TOOLTIP, "벌집틀: %s / %s개")
        add(MechanicalBeehiveBlock.MOVE_BEES, "벌집틀을 빼려면 벌 %s마리를 먼저 옮기세요.")
    }

    companion object {
        fun gather(event: GatherDataEvent) {
            event.generator.addProvider(event.includeClient(), KoKrLanguageProvider(event.generator.packOutput))
        }
    }
}
