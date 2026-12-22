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
        String purpose = switch (id.getPath()) {
            case "speed_upgrade" -> "Speeds up a worker’s tasks by 50%.";
            case "corner_foundation" -> "Marks a corner of a building site.";
            case "network_dowsing_rod" -> "Highlights nearby network blocks.";
            case "encased_cable" -> "Carries a Refined Storage connection.";
            default -> null;
        };
        if (purpose == null) return;
        tip.add(Component.translatableWithFallback("tooltip.mad_core." + id.getPath() + ".purpose",
            purpose).withStyle(ChatFormatting.YELLOW));
        switch (id.getPath()) {
            case "speed_upgrade" -> {
                tip.add(Component.translatableWithFallback("tooltip.mad_core.speed_upgrade.action",
                    "Right-click a controller with this upgrade.").withStyle(ChatFormatting.AQUA));
                tip.add(Component.translatableWithFallback("tooltip.mad_core.speed_upgrade.detail",
                    "Up to 4 per controller.").withStyle(ChatFormatting.GRAY));
            }
            case "corner_foundation" -> {
                tip.add(Component.translatableWithFallback("tooltip.mad_core.corner_foundation.action",
                    "Use three with a controller in a 5×5 square.").withStyle(ChatFormatting.AQUA));
                tip.add(Component.translatableWithFallback("tooltip.mad_core.corner_foundation.detail",
                    "Place one block at each corner.").withStyle(ChatFormatting.GRAY));
            }
            case "network_dowsing_rod" -> {
                tip.add(Component.translatableWithFallback("tooltip.mad_core.network_dowsing_rod.action",
                    "Hold right-click with the rod in your main hand.").withStyle(ChatFormatting.AQUA));
            }
            case "encased_cable" -> {
                tip.add(Component.translatableWithFallback("tooltip.mad_core.encased_cable.action",
                    "Place between cables or devices.").withStyle(ChatFormatting.AQUA));
            }
        }
    }
}
