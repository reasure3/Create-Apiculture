package io.github.reasure3.createapiculture.registry

import io.github.reasure3.createapiculture.CreateApiculture
import io.github.reasure3.createapiculture.content.bee.StoredBee
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.network.codec.ByteBufCodecs
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister

object ModDataComponents {
    private val components = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateApiculture.ID)

    val STORED_BEES: DeferredHolder<DataComponentType<*>, DataComponentType<List<StoredBee>>> =
        components.registerComponentType("stored_bees") {
            it.persistent(StoredBee.CODEC.listOf())
                .networkSynchronized(StoredBee.STREAM_CODEC.apply(ByteBufCodecs.list()))
        }

    fun register(modBus: IEventBus) {
        components.register(modBus)
    }
}
