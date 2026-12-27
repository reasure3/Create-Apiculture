package io.github.reasure3.createapiculture

import com.simibubi.create.foundation.data.CreateRegistrate
import io.github.reasure3.createapiculture.datagen.KoKrLanguageProvider
import io.github.reasure3.createapiculture.registry.ModBlockEntities
import io.github.reasure3.createapiculture.registry.ModBlocks
import io.github.reasure3.createapiculture.registry.ModCreativeTabs
import io.github.reasure3.createapiculture.registry.ModDataComponents
import io.github.reasure3.createapiculture.registry.ModItems
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

@Mod(CreateApiculture.ID)
class CreateApiculture(modBus: IEventBus) {
    companion object {
        const val ID = "createapiculture"
        val LOGGER: Logger = LogManager.getLogger(ID)
        val REGISTRATE: CreateRegistrate = CreateRegistrate.create(ID)
    }

    init {
        ModDataComponents.register(modBus)
        ModCreativeTabs.register(modBus)
        ModItems.register()
        ModBlocks.register()
        ModBlockEntities.register()
        REGISTRATE.registerEventListeners(modBus)
        modBus.addListener(KoKrLanguageProvider::gather)
    }
}
