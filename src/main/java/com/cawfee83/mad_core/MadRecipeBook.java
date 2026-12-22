package com.cawfee83.mad_core;

import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class MadRecipeBook {
    private static final Set<String> MODULES = Set.of(
        "mad_core", "mad_farming", "mad_mining", "mad_logistics", "mad_utilities"
    );

    static void register() {
        NeoForge.EVENT_BUS.addListener(MadRecipeBook::onLogin);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var book = player.getRecipeBook();
        boolean changed = false;
        for (var holder : player.serverLevel().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (!MODULES.contains(holder.id().getNamespace()) || holder.value().isSpecial()
                    || book.contains(holder)) continue;
            book.add(holder);
            changed = true;
        }
        // INIT syncs known recipes and preserves existing highlights without
        // triggering the client's ADD notifications for this batch.
        if (changed) book.sendInitialRecipeBook(player);
    }

    private MadRecipeBook() {}
}
