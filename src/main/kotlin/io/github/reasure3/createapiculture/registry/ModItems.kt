package io.github.reasure3.createapiculture.registry

import com.tterrag.registrate.util.entry.ItemEntry
import io.github.reasure3.createapiculture.CreateApiculture.Companion.REGISTRATE
import io.github.reasure3.createapiculture.content.bee.BeeAdmissionIssue
import io.github.reasure3.createapiculture.content.bee.BeeCatcherItem
import net.minecraft.world.item.Item

object ModItems {
    val BEE_FRAME: ItemEntry<Item> = REGISTRATE.item("bee_frame", ::Item)
        .register()

    val BEE_CATCHER: ItemEntry<BeeCatcherItem> = REGISTRATE.item("bee_catcher", ::BeeCatcherItem)
        .properties { it.stacksTo(64).component(ModDataComponents.STORED_BEES.get(), emptyList()) }
        .model { context, provider ->
            val parent = provider.mcLoc("item/generated")
            val closed = provider.withExistingParent("${context.name}_closed", parent)
                .texture("layer0", provider.modLoc("item/${context.name}_closed"))
            provider.withExistingParent(context.name, parent)
                .texture("layer0", provider.modLoc("item/${context.name}_open"))
                .override().predicate(BeeCatcherItem.OCCUPIED, 1f).model(closed).end()
        }
        .register()

    fun register() {
        REGISTRATE.addRawLang(BeeCatcherItem.COUNT, "Bees: %s / %s")
        REGISTRATE.addRawLang(BeeCatcherItem.INELIGIBLE, "Cannot enter hive: %s")
        REGISTRATE.addRawLang(BeeAdmissionIssue.BABY.translationKey, " - Baby × %s")
        REGISTRATE.addRawLang(BeeAdmissionIssue.STUNG.translationKey, " - Dying × %s")
        REGISTRATE.addRawLang(BeeAdmissionIssue.DEAD.translationKey, " - Dead × %s")
        REGISTRATE.addRawLang(BeeCatcherItem.CAPTURE, "Right-click a bee to catch it or a Mechanical Beehive to add bees.")
        REGISTRATE.addRawLang(BeeCatcherItem.TRANSFER, "Shift + right-click a Mechanical Beehive to take out one bee.")
        REGISTRATE.addRawLang(BeeCatcherItem.RELEASE, "Shift + right-click another block to release one bee.")
    }
}
