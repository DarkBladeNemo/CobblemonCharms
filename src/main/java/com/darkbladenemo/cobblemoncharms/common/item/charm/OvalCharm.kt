package com.darkbladenemo.cobblemoncharms.common.item.charm

import com.darkbladenemo.cobblemoncharms.client.util.ClientTooltipUtils
import com.darkbladenemo.cobblemoncharms.common.config.Config
import com.darkbladenemo.cobblemoncharms.common.util.CompatUtils
import com.darkbladenemo.cobblemoncharms.init.ModDataComponents
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.TooltipFlag

class OvalCharm @JvmOverloads constructor(
    properties: Properties = Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
) : Item(properties) {

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)

        val data = stack.get(ModDataComponents.OVAL_CHARM_DATA.get())
        val multiplier = data?.multiplier() ?: Config.OVAL_CHARM_MULTIPLIER.get().toFloat()

        tooltipComponents.add(Component.translatable("item.cobblemoncharms.oval_charm.tooltip"))
        tooltipComponents.add(
            Component.translatable("tooltip.cobblemoncharms.oval_boost", String.format("§a%.1f", multiplier))
        )

        if (!CompatUtils.isCobbreedingLoaded()) {
            tooltipComponents.add(
                Component.translatable("item.cobblemoncharms.status.requires_cobbreeding")
                    .withStyle(ChatFormatting.RED)
            )
            return
        }

        ClientTooltipUtils.appendStatusTooltip(
            tooltipComponents,
            enabled = Config.ENABLE_OVAL_CHARM.get(),
            advancementPath = "utility_charm/oval_charm",
            advancementLabel = "Oval Charm"
        )
    }
}