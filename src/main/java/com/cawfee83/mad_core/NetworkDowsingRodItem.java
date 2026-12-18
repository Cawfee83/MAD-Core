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
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import java.util.List;
import java.util.function.Consumer;

@Mod.EventBusSubscriber(modid=MadCore.MOD_ID,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class NetworkDowsingRodItem extends Item implements com.cawfee83.mad_core.SurveyRod {
    public NetworkDowsingRodItem(Properties properties){super(properties);}
    @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tooltip,TooltipFlag flag){
        tooltip.add(Component.translatable("tooltip.mad_core.network_dowsing_rod").withStyle(ChatFormatting.GRAY));
    }
    @Override public int getUseDuration(ItemStack stack){return 72000;}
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
    private static void intercept(PlayerInteractEvent event){
        if(!event.getEntity().getMainHandItem().is(MadCore.NETWORK_DOWSING_ROD.get()))return;
        event.setCancellationResult(event.getHand()==InteractionHand.MAIN_HAND?InteractionResult.PASS:InteractionResult.FAIL);
        event.setCanceled(true);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onBlock(PlayerInteractEvent.RightClickBlock event){intercept(event);}
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onEntityAt(PlayerInteractEvent.EntityInteractSpecific event){intercept(event);}
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void onEntity(PlayerInteractEvent.EntityInteract event){intercept(event);}
    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer){
        consumer.accept(new com.cawfee83.mad_core.client.DowsingRodVisuals());
    }
}
