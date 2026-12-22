package com.cawfee83.mad_core;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Keep the original name and any player or third-party lore intact. */
final class ItemHints {
    private ItemHints() {}

    static void append(ItemTooltipEvent event) {
        var id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        if (id == null || !id.getNamespace().equals("mad_core")) return;
        var tip = event.getToolTip();
        switch (id.getPath()) {
            case "speed_upgrade" -> {
                tip.add(Component.translatableWithFallback("tooltip.mad_core.speed_upgrade.line1",
                    "Insert in a controller’s Upgrades tab.").withStyle(ChatFormatting.AQUA));
                tip.add(Component.translatableWithFallback("tooltip.mad_core.speed_upgrade.line2",
                    "+50% work speed each · Up to 4").withStyle(ChatFormatting.GRAY));
            }
            case "corner_foundation" -> {
                tip.add(Component.translatableWithFallback("tooltip.mad_core.corner_foundation.line1",
                    "Use three with a controller in a 5×5 square.").withStyle(ChatFormatting.AQUA));
                tip.add(Component.translatableWithFallback("tooltip.mad_core.corner_foundation.line2",
                    "Place one block at each corner.").withStyle(ChatFormatting.GRAY));
            }
            case "network_dowsing_rod" -> {
                tip.add(Component.translatableWithFallback("tooltip.mad_core.network_dowsing_rod.line1",
                    "Hold right-click with the rod in your main hand.").withStyle(ChatFormatting.AQUA));
                tip.add(Component.translatableWithFallback("tooltip.mad_core.network_dowsing_rod.line2",
                    "Highlights nearby network blocks.").withStyle(ChatFormatting.GRAY));
            }
            case "encased_cable" -> {
                tip.add(Component.translatableWithFallback("tooltip.mad_core.encased_cable.line1",
                    "Connect Refined Storage devices through walls.").withStyle(ChatFormatting.AQUA));
            }
        }
    }
}
