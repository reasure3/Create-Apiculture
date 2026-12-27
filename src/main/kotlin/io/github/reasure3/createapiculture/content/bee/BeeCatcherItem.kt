package io.github.reasure3.createapiculture.content.bee

import io.github.reasure3.createapiculture.CreateApiculture
import io.github.reasure3.createapiculture.content.hive.MechanicalBeehiveBlock
import io.github.reasure3.createapiculture.content.hive.MechanicalBeehiveBlockEntity
import io.github.reasure3.createapiculture.registry.ModDataComponents
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.Bee
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.context.UseOnContext

class BeeCatcherItem(properties: Properties) : Item(properties) {
    companion object {
        const val CAPACITY = 3
        val OCCUPIED: ResourceLocation = ResourceLocation.fromNamespaceAndPath(CreateApiculture.ID, "occupied")
        const val COUNT = "item.createapiculture.bee_catcher.count"
        const val INELIGIBLE = "item.createapiculture.bee_catcher.ineligible"
        const val CAPTURE = "item.createapiculture.bee_catcher.capture"
        const val TRANSFER = "item.createapiculture.bee_catcher.transfer"
        const val RELEASE = "item.createapiculture.bee_catcher.release"

        fun bees(stack: ItemStack): List<StoredBee> =
            stack.getOrDefault(ModDataComponents.STORED_BEES.get(), emptyList())
    }

    override fun getMaxStackSize(stack: ItemStack): Int =
        if (bees(stack).isEmpty()) super.getMaxStackSize(stack) else 1

    override fun interactLivingEntity(
        stack: ItemStack, player: Player, target: LivingEntity, hand: InteractionHand
    ): InteractionResult {
        if (target !is Bee || !target.isAlive) return InteractionResult.PASS

        // Creative mode passes a copy, so modify the actual held stack.
        val catcher = player.getItemInHand(hand)
        val occupants = bees(catcher)
        if (occupants.size >= CAPACITY) return InteractionResult.FAIL
        if (player.level().isClientSide) return InteractionResult.SUCCESS

        val stored = StoredBee.of(target) ?: return InteractionResult.FAIL
        fillCatcher(player, catcher, occupants + stored)
        // Discarding the bee also dismounts its passengers without removing them.
        target.discard()
        return InteractionResult.CONSUME
    }

    private fun fillCatcher(player: Player, catcher: ItemStack, occupants: List<StoredBee>) {
        // Keep the original stack in hand so vanilla still sees it after the interaction.
        val remaining = if (catcher.count > 1) catcher.split(catcher.count - 1) else ItemStack.EMPTY
        catcher.set(ModDataComponents.STORED_BEES.get(), occupants)
        if (!remaining.isEmpty) player.inventory.placeItemBackInInventory(remaining)
    }

    // Handle hive transfers before creative mode restores the stack count after useOn.
    override fun onItemUseFirst(stack: ItemStack, context: UseOnContext): InteractionResult {
        val level = context.level
        if (level.getBlockState(context.clickedPos).block !is MechanicalBeehiveBlock) return InteractionResult.PASS
        val player = context.player ?: return InteractionResult.PASS
        val occupants = bees(stack)
        val extracting = context.isSecondaryUseActive
        if (extracting && occupants.size >= CAPACITY) return InteractionResult.FAIL
        if (!extracting && occupants.isEmpty()) return InteractionResult.PASS
        if (level.isClientSide) return InteractionResult.SUCCESS

        val hive = level.getBlockEntity(context.clickedPos) as? MechanicalBeehiveBlockEntity
            ?: return InteractionResult.FAIL
        if (extracting) {
            val bee = hive.extractBee() ?: return InteractionResult.FAIL
            // Prepend so repeated extractions preserve the hive's order in the catcher.
            fillCatcher(player, stack, listOf(bee) + occupants)
        } else {
            val remaining = hive.admitBees(occupants)
            if (remaining.size == occupants.size) return InteractionResult.FAIL
            stack.set(ModDataComponents.STORED_BEES.get(), remaining)
        }
        return InteractionResult.CONSUME
    }

    override fun useOn(context: UseOnContext): InteractionResult {
        // Only release a bee on secondary use (Shift + right-click by default).
        if (!context.isSecondaryUseActive) return InteractionResult.PASS

        val level = context.level
        if (level.getBlockState(context.clickedPos).block is MechanicalBeehiveBlock) return InteractionResult.PASS

        val stack = context.itemInHand
        val occupants = bees(stack)
        val stored = occupants.lastOrNull() ?: return InteractionResult.PASS
        if (level.isClientSide) return InteractionResult.SUCCESS

        val pos = context.clickedPos.relative(context.clickedFace)
        if (!level.isInWorldBounds(pos) || !level.worldBorder.isWithinBounds(pos)) return InteractionResult.FAIL
        val bee = stored.createEntity(level) ?: return InteractionResult.FAIL
        bee.moveTo(pos.x + 0.5, pos.y + 0.5 - bee.bbHeight / 2, pos.z + 0.5, context.rotation, 0f)
        if (!level.noCollision(bee) || !level.addFreshEntity(bee)) return InteractionResult.FAIL

        stack.set(ModDataComponents.STORED_BEES.get(), occupants.dropLast(1))
        return InteractionResult.CONSUME
    }

    override fun appendHoverText(
        stack: ItemStack, context: TooltipContext, tooltip: MutableList<Component>, flag: TooltipFlag
    ) {
        val occupants = bees(stack)
        tooltip.add(Component.translatable(COUNT, occupants.size, CAPACITY).withStyle(ChatFormatting.GOLD))
        val issues = occupants.mapNotNull { it.admissionIssue() }.groupingBy { it }.eachCount()
        if (issues.isNotEmpty()) {
            tooltip.add(Component.translatable(INELIGIBLE, issues.values.sum()).withStyle(ChatFormatting.RED))
            for (issue in BeeAdmissionIssue.entries) {
                val count = issues[issue] ?: continue
                tooltip.add(Component.translatable(issue.translationKey, count).withStyle(ChatFormatting.GRAY))
            }
        }
        tooltip.add(Component.translatable(CAPTURE).withStyle(ChatFormatting.GRAY))
        tooltip.add(Component.translatable(TRANSFER).withStyle(ChatFormatting.GRAY))
        tooltip.add(Component.translatable(RELEASE).withStyle(ChatFormatting.GRAY))
    }
}
