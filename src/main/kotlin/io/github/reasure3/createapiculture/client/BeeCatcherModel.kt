package io.github.reasure3.createapiculture.client

import io.github.reasure3.createapiculture.CreateApiculture
import io.github.reasure3.createapiculture.content.bee.BeeCatcherItem
import io.github.reasure3.createapiculture.registry.ModItems
import net.minecraft.client.renderer.item.ItemProperties
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent

@EventBusSubscriber(modid = CreateApiculture.ID, value = [Dist.CLIENT])
object BeeCatcherModel {
    @SubscribeEvent
    fun setup(event: FMLClientSetupEvent) {
        event.enqueueWork {
            ItemProperties.register(ModItems.BEE_CATCHER.get(), BeeCatcherItem.OCCUPIED) { stack, _, _, _ ->
                if (BeeCatcherItem.bees(stack).isEmpty()) 0f else 1f
            }
        }
    }
}
