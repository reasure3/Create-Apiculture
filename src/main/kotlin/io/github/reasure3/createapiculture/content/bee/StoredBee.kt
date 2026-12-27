package io.github.reasure3.createapiculture.content.bee

import com.mojang.serialization.Codec
import io.netty.buffer.ByteBuf
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.animal.Bee
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.level.Level

data class StoredBee(val entityData: CustomData) {
    /** The caller positions the restored bee and adds it to the world. */
    fun createEntity(level: Level): Bee? {
        val tag = entityData.copyTag()
        excludedTags.forEach(tag::remove)
        val bee = EntityType.loadEntityRecursive(tag, level) { it } as? Bee ?: return null
        // Keep the bee airborne until its flight AI takes over.
        bee.isNoGravity = true
        return bee
    }

    companion object {
        val CODEC: Codec<StoredBee> = CustomData.CODEC_WITH_ID.fieldOf("entity_data")
            .xmap(::StoredBee, StoredBee::entityData).codec()
        val STREAM_CODEC: StreamCodec<ByteBuf, StoredBee> = ByteBufCodecs.fromCodec(CODEC)

        // Keep pollination counters and remembered locations for release back into the world.
        private val excludedTags = listOf(
            // Entity identity and movement
            "UUID", "Pos", "Motion", "Rotation", "OnGround", "NoGravity", "FallDistance", "PortalCooldown",

            // Riding and leash connections
            "Passengers", "leash",

            // Temporary living entity state
            "Air", "HurtTime", "HurtByTimestamp", "DeathTime", "FallFlying",
            "SleepingX", "SleepingY", "SleepingZ",

            // AI memories
            "Brain"
        )

        fun of(bee: Bee): StoredBee? {
            val tag = CompoundTag()
            if (!bee.saveAsPassenger(tag)) return null
            excludedTags.forEach(tag::remove)
            return StoredBee(CustomData.of(tag))
        }
    }
}
