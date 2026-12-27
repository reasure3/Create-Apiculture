package io.github.reasure3.createapiculture.registry

import io.github.reasure3.createapiculture.CreateApiculture
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.item.CreativeModeTab
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

object ModCreativeTabs {
    private val tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateApiculture.ID)
    const val TITLE = "itemGroup.${CreateApiculture.ID}.main"

    val MAIN: DeferredHolder<CreativeModeTab, CreativeModeTab> = tabs.register("main", Supplier {
        CreativeModeTab.builder()
            .title(Component.translatable(TITLE))
            .icon { ModItems.BEE_FRAME.asStack() }
            .build()
    })

    fun register(modBus: IEventBus) {
        tabs.register(modBus)
        CreateApiculture.REGISTRATE.defaultCreativeTab(checkNotNull(MAIN.key))
        CreateApiculture.REGISTRATE.addRawLang(TITLE, "Create: Apiculture")
    }
}
