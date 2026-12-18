package com.cawfee83.mad_core;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.List;
import java.util.function.Consumer;

@EventBusSubscriber(modid=MadCore.MOD_ID)
public final class NetworkDowsingRodItem extends Item implements com.cawfee83.mad_core.SurveyRod {
    public NetworkDowsingRodItem(Properties properties){super(properties);}
    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> tooltip,TooltipFlag flag){
        tooltip.add(Component.translatable("tooltip.mad_core.network_dowsing_rod").withStyle(ChatFormatting.GRAY));
    }
    @Override public int getUseDuration(ItemStack stack,net.minecraft.world.entity.LivingEntity entity){return 72000;}
    @Override public UseAnim getUseAnimation(ItemStack stack){return UseAnim.NONE;}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);
        if(hand!=InteractionHand.MAIN_HAND)return InteractionResultHolder.pass(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }
    // PASS deliberately routes the targeted click to the ordinary main-hand
    // item-use path (including the normal serverbound use-item packet).
    // Cancel on both logical sides before the target performs any action.
    private static void intercept(PlayerInteractEvent event, ICancellableEvent cancellable,
                                  Consumer<InteractionResult> result) {
        if (!event.getEntity().getMainHandItem().is(MadCore.NETWORK_DOWSING_ROD.get())) {
            return;
        }
        result.accept(event.getHand() == InteractionHand.MAIN_HAND ? InteractionResult.PASS : InteractionResult.FAIL);
        cancellable.setCanceled(true);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onBlock(PlayerInteractEvent.RightClickBlock event){intercept(event, event, event::setCancellationResult);}
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onEntityAt(PlayerInteractEvent.EntityInteractSpecific event){intercept(event, event, event::setCancellationResult);}
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onEntity(PlayerInteractEvent.EntityInteract event){intercept(event, event, event::setCancellationResult);}
}
