package io.github.reasure3.createapiculture.content.hive

import com.mojang.serialization.MapCodec
import com.simibubi.create.content.equipment.wrench.IWrenchable
import com.simibubi.create.foundation.block.IBE
import io.github.reasure3.createapiculture.registry.ModBlockEntities
import io.github.reasure3.createapiculture.registry.ModDataComponents
import io.github.reasure3.createapiculture.registry.ModItems
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.phys.BlockHitResult

class MechanicalBeehiveBlock(properties: Properties) :
    HorizontalDirectionalBlock(properties), IBE<MechanicalBeehiveBlockEntity>, IWrenchable {

    companion object {
        val CODEC: MapCodec<MechanicalBeehiveBlock> = simpleCodec(::MechanicalBeehiveBlock)
        const val BEES_TOOLTIP = "block.createapiculture.mechanical_beehive.bees"
        const val FRAMES_TOOLTIP = "block.createapiculture.mechanical_beehive.frames"
        const val MAX_FRAMES = 3
        const val MOVE_BEES = "block.createapiculture.mechanical_beehive.move_bees"
        val FRAMES: IntegerProperty = IntegerProperty.create("frames", 0, MAX_FRAMES)
        val HONEY_LEVEL: IntegerProperty = IntegerProperty.create("honey_level", 0, 2)
        val VENTILATED: BooleanProperty = BooleanProperty.create("ventilated")

        fun capacityFor(frames: Int): Int = 3 * (1 + frames)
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

    override fun useItemOn(
        stack: ItemStack, state: BlockState, level: Level, pos: BlockPos,
        player: Player, hand: InteractionHand, hit: BlockHitResult
    ): ItemInteractionResult {
        val inserting = stack.`is`(ModItems.BEE_FRAME.get())
        val removing = hand == InteractionHand.MAIN_HAND && stack.isEmpty &&
            player.offhandItem.isEmpty && player.isShiftKeyDown
        if (!inserting && !removing) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit)
        }

        val frames = state.getValue(FRAMES)
        val next = if (inserting) frames + 1 else frames - 1
        if (next !in 0..MAX_FRAMES) return ItemInteractionResult.FAIL

        if (!level.isClientSide) {
            val hive = level.getBlockEntity(pos) as? MechanicalBeehiveBlockEntity
                ?: return ItemInteractionResult.FAIL
            val excess = hive.beeCount - capacityFor(next)
            if (removing && excess > 0) {
                player.displayClientMessage(Component.translatable(MOVE_BEES, excess), true)
                return ItemInteractionResult.FAIL
            }
            if (!level.setBlockAndUpdate(pos, state.setValue(FRAMES, next))) return ItemInteractionResult.FAIL
            if (inserting) {
                stack.consume(1, player)
            } else if (!player.isCreative) {
                player.inventory.placeItemBackInInventory(ModItems.BEE_FRAME.asStack())
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide)
    }

    override fun appendHoverText(
        stack: ItemStack, context: Item.TooltipContext, tooltip: MutableList<Component>, flag: TooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltip, flag)
        val bees = stack.get(ModDataComponents.STORED_BEES.get())?.size ?: 0
        val frames = stack.get(DataComponents.BLOCK_STATE)?.get(FRAMES) ?: 0
        tooltip.add(Component.translatable(BEES_TOOLTIP, bees, capacityFor(frames)).withStyle(ChatFormatting.GOLD))
        tooltip.add(Component.translatable(FRAMES_TOOLTIP, frames, MAX_FRAMES).withStyle(ChatFormatting.GRAY))
    }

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
