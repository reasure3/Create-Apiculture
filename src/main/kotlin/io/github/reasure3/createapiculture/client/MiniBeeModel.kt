package io.github.reasure3.createapiculture.client

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import io.github.reasure3.createapiculture.CreateApiculture
import net.minecraft.client.model.Model
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.EntityRenderersEvent
import kotlin.math.PI

class MiniBeeModel(root: ModelPart) : Model(RenderType::entityTranslucentCull) {
    val body: ModelPart = root.getChild("body")
    val leftWing: ModelPart = body.getChild("left_wing")
    val rightWing: ModelPart = body.getChild("right_wing")

    override fun renderToBuffer(
        poseStack: PoseStack,
        buffer: VertexConsumer,
        packedLight: Int,
        packedOverlay: Int,
        color: Int
    ) {
        body.render(poseStack, buffer, packedLight, packedOverlay, color)
    }

    companion object {
        val LAYER = ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(CreateApiculture.ID, "mini_bee"), "main")
        val TEXTURE: ResourceLocation = ResourceLocation.fromNamespaceAndPath(CreateApiculture.ID, "textures/entity/mini_bee.png")

        private const val TILT = (PI / 8).toFloat()
        private const val WING_ANGLE = (PI / 4).toFloat()

        fun createLayer(): LayerDefinition {
            val mesh = MeshDefinition()
            val body = mesh.root.addOrReplaceChild(
                "body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2f, -2f, -3f, 4f, 4f, 6f),
                PartPose.ZERO
            )

            // ModelPart uses downward-positive Y. Each wing rotates about its inner edge.
            for ((side, sign) in listOf("left" to -1f, "right" to 1f)) {
                val left = sign < 0f
                body.addOrReplaceChild(
                    "${side}_wing",
                    CubeListBuilder.create().texOffs(if (left) 0 else 10, 10).addBox(
                        if (left) -3f else 0f, 0f, 0f, 3f, 0f, 4f, setOf(Direction.UP, Direction.DOWN)
                    ),
                    PartPose.offsetAndRotation(sign, -2f, -1f, 0f, 0f, -sign * WING_ANGLE)
                )

                // Shrink the geometry while retaining whole-texel UVs on the 1 x 2 x 2 boxes.
                body.addOrReplaceChild(
                    "${side}_antenna",
                    CubeListBuilder.create().texOffs(20, 0).addBox(
                        -0.5f, -1.45f, -1.025f, 1f, 2f, 2f, CubeDeformation(-0.18f, -0.25f, -0.675f)
                    ),
                    PartPose.offsetAndRotation(sign, -2f, -3f, 0f, 0f, sign * TILT)
                )
                val legs = CubeListBuilder.create().texOffs(20, 0)
                for (z in listOf(-2f, 0f, 2f)) {
                    legs.addBox(
                        -0.5f, -0.425f, z - 1f, 1f, 2f, 2f, CubeDeformation(-0.26f, -0.325f, -0.7375f)
                    )
                }
                body.addOrReplaceChild(
                    "${side}_legs", legs,
                    PartPose.offsetAndRotation(sign * 1.45f, 2f, 0f, 0f, 0f, -sign * TILT)
                )
            }
            return LayerDefinition.create(mesh, 32, 16)
        }
    }
}

@EventBusSubscriber(modid = CreateApiculture.ID, value = [Dist.CLIENT])
object MiniBeeModelLayers {
    @SubscribeEvent
    fun register(event: EntityRenderersEvent.RegisterLayerDefinitions) {
        event.registerLayerDefinition(MiniBeeModel.LAYER) { MiniBeeModel.createLayer() }
    }
}
