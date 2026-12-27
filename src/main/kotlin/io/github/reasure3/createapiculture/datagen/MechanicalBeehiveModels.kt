package io.github.reasure3.createapiculture.datagen

import com.tterrag.registrate.providers.RegistrateBlockstateProvider
import io.github.reasure3.createapiculture.content.hive.MechanicalBeehiveBlock
import net.neoforged.neoforge.client.model.generators.ModelFile

object MechanicalBeehiveModels {
    fun generate(block: MechanicalBeehiveBlock, provider: RegistrateBlockstateProvider) {
        val base = provider.blockTexture(block)
        val variants = mutableMapOf<String, ModelFile>()

        provider.horizontalBlock(block) { state ->
            val frames = state.getValue(MechanicalBeehiveBlock.FRAMES)
            val honey = state.getValue(MechanicalBeehiveBlock.HONEY_LEVEL)
            val ventilated = state.getValue(MechanicalBeehiveBlock.VENTILATED)

            val front = if (ventilated) "on_$honey" else "off_$honey"
            val name = "${front}_$frames"
            variants.getOrPut(name) {
                provider.models().withExistingParent("${base.path}/$name", base)
                    .texture("front", base.withSuffix("/front_$front"))
                    .texture("top", base.withSuffix("/top_$frames"))
                    .texture("back", base.withSuffix("/back"))
                    .texture("side", base.withSuffix("/side"))
                    .texture("bottom", base.withSuffix("/bottom"))
            }
        }
    }
}
