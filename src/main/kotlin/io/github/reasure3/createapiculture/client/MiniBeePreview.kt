package io.github.reasure3.createapiculture.client

import com.mojang.math.Axis
import io.github.reasure3.createapiculture.CreateApiculture
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.commands.Commands
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent
import net.neoforged.neoforge.client.event.RenderLevelStageEvent
import kotlin.math.cos
import kotlin.math.sin

// Development-only visual check. No world entities or server commands.
@EventBusSubscriber(modid = CreateApiculture.ID, value = [Dist.CLIENT])
object MiniBeePreview {
    private data class Preview(
        val center: Vec3,
        val yaw: Float,
        val orbit: Boolean,
        val startTick: Long,
        val model: MiniBeeModel
    )

    private var preview: Preview? = null

    @SubscribeEvent
    fun register(event: RegisterClientCommandsEvent) {
        if (FMLEnvironment.production) return
        event.dispatcher.register(
            Commands.literal("minibee")
                .executes { show(false) }
                .then(Commands.literal("fly").executes { show(true) })
                .then(Commands.literal("off").executes {
                    preview = null
                    1
                })
        )
    }

    private fun show(orbit: Boolean): Int {
        val client = Minecraft.getInstance()
        val player = client.player ?: return 0
        val center = player.eyePosition.add(player.lookAngle.scale(if (orbit) 3.0 else 1.5))
        preview = Preview(
            center, player.yRot, orbit, player.level().gameTime,
            MiniBeeModel(client.entityModels.bakeLayer(MiniBeeModel.LAYER))
        )
        return 1
    }

    @SubscribeEvent
    fun clear(event: ClientPlayerNetworkEvent.LoggingOut) {
        preview = null
    }

    @SubscribeEvent
    fun render(event: RenderLevelStageEvent) {
        val bee = preview ?: return
        if (event.stage != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return
        val client = Minecraft.getInstance()
        val level = client.level ?: return
        val age = (level.gameTime - bee.startTick).toFloat() + event.partialTick.getGameTimeDeltaPartialTick(true)
        val phase = age * 0.065f
        val position = if (bee.orbit) {
            bee.center.add(cos(phase.toDouble()), 0.0, sin(phase.toDouble()))
        } else bee.center
        val offset = position.subtract(event.camera.position)
        if (offset.lengthSqr() > 32.0 * 32.0) return

        bee.model.animateFlight(age)
        val pose = event.poseStack
        val buffers = client.renderBuffers().bufferSource()
        val type = bee.model.renderType(MiniBeeModel.TEXTURE)
        pose.pushPose()
        try {
            pose.translate(offset.x, offset.y, offset.z)
            pose.mulPose(if (bee.orbit) Axis.YP.rotation(Math.PI.toFloat() - phase) else Axis.YP.rotationDegrees(-bee.yaw))
            pose.scale(-1f, -1f, 1f)
            val light = LevelRenderer.getLightColor(level, BlockPos.containing(position))
            bee.model.renderToBuffer(pose, buffers.getBuffer(type), light, OverlayTexture.NO_OVERLAY)
            buffers.endBatch(type)
        } finally {
            pose.popPose()
        }
    }
}
