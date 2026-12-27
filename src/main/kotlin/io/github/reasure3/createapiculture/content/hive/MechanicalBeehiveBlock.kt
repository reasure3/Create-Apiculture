package io.github.reasure3.createapiculture.content.hive

import com.mojang.serialization.MapCodec
import com.simibubi.create.content.equipment.wrench.IWrenchable
import com.simibubi.create.foundation.block.IBE
import io.github.reasure3.createapiculture.registry.ModBlockEntities
import io.github.reasure3.createapiculture.registry.ModDataComponents
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.IntegerProperty

class MechanicalBeehiveBlock(properties: Properties) :
    HorizontalDirectionalBlock(properties), IBE<MechanicalBeehiveBlockEntity>, IWrenchable {

    companion object {
        val CODEC: MapCodec<MechanicalBeehiveBlock> = simpleCodec(::MechanicalBeehiveBlock)
        val FRAMES: IntegerProperty = IntegerProperty.create("frames", 0, 3)
        val HONEY_LEVEL: IntegerProperty = IntegerProperty.create("honey_level", 0, 2)
        val VENTILATED: BooleanProperty = BooleanProperty.create("ventilated")
    }

    init {
        registerDefaultState(
            stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(FRAMES, 0)
                .setValue(HONEY_LEVEL, 0)
                .setValue(VENTILATED, false)
        )
    }

    override fun codec() = CODEC

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(FACING, FRAMES, HONEY_LEVEL, VENTILATED)
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState =
        defaultBlockState().setValue(FACING, context.horizontalDirection.opposite)

    // Creative breaking skips the loot table. Preserve occupied hives like vanilla beehives.
    override fun playerWillDestroy(level: Level, pos: BlockPos, state: BlockState, player: Player): BlockState {
        if (!level.isClientSide && player.isCreative) {
            val hive = level.getBlockEntity(pos) as? MechanicalBeehiveBlockEntity
            val contents = hive?.collectComponents()
            if (contents != null && contents.has(ModDataComponents.STORED_BEES.get())) {
                val drop = ItemStack(this)
                drop.applyComponents(contents)
                popResource(level, pos, drop)
            }
        }
        return super.playerWillDestroy(level, pos, state, player)
    }

    override fun getBlockEntityClass() = MechanicalBeehiveBlockEntity::class.java

    override fun getBlockEntityType(): BlockEntityType<MechanicalBeehiveBlockEntity> = ModBlockEntities.MECHANICAL_BEEHIVE.get()
}
