package io.github.reasure3.createapiculture.registry

import com.tterrag.registrate.util.entry.ItemEntry
import io.github.reasure3.createapiculture.CreateApiculture.Companion.REGISTRATE
import net.minecraft.world.item.Item

object ModItems {
    val BEE_FRAME: ItemEntry<Item> = REGISTRATE.item("bee_frame", ::Item)
        .register()

    // Trigger Kotlin object initialization before registry events fire.
    fun register() = Unit
}
