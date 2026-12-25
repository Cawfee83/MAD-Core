package com.cawfee83.mad_core.construction;

import com.cawfee83.mad_core.MadCore;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** The paper carries a snapshot of outstanding materials, never inventory contents.
 * The client counts carried stacks with the very same predicates as the kit. */
@EventBusSubscriber(modid=MadCore.MOD_ID)
public final class ShoppingList extends Item {
    public static final int BUTTON=60;
    private static final String ID="mad_core:shopping_project";
    private record Design(List<ConstructionKit.Material> rows,Function<BlockEntity,int[]> remaining){}
    private static final Map<String,Design> designs=new ConcurrentHashMap<>();
    public ShoppingList(){super(new Properties().stacksTo(1));}
    public static void register(String name,List<ConstructionKit.Material> rows,Function<BlockEntity,int[]> remaining){
        if(designs.putIfAbsent(name,new Design(List.copyOf(rows),remaining))!=null)
            throw new IllegalArgumentException("Duplicate kit "+name);
    }
    public static int[] remaining(ConstructionKit kit){
        int[] result=new int[kit.recipe.size()];
        for(int i=0;i<result.length;i++)result[i]=Math.max(0,kit.recipe.get(i).required()-kit.count(i));
        return result;
    }
    public static void finish(BlockEntity be){
        be.getPersistentData().remove(ID);
        be.setChanged();
    }
    private static CompoundTag read(ItemStack stack){
        return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
    }
    private static boolean paper(ItemStack stack){return stack.is(MadCore.SHOPPING_LIST.get());}
    public static boolean issue(ServerPlayer player,BlockEntity be,String name){
        var design=designs.get(name);
        if(design==null||be.isRemoved()||be.getLevel()!=player.serverLevel())return false;
        var needed=design.remaining.apply(be);
        if(needed==null)return false;
        var source=be.getPersistentData();
        var id=source.hasUUID(ID)?source.getUUID(ID):UUID.randomUUID();
        var inv=player.getInventory();
        int slot=-1;
        for(int i=0;i<inv.getContainerSize();i++){
            var stack=inv.getItem(i);
            if(!paper(stack))continue;
            var data=read(stack);
            if(data.hasUUID(ID)&&id.equals(data.getUUID(ID))&&name.equals(data.getString("Design"))){
                slot=i;break;
            }
        }
        boolean refresh=slot>=0;
        if(!refresh)slot=inv.getFreeSlot();
        if(slot<0){
            player.displayClientMessage(Component.literal("Make room for a shopping list."),true);
            return false;
        }
        source.putUUID(ID,id);
        be.setChanged();
        var tag=refresh?read(inv.getItem(slot)):new CompoundTag();
        tag.putUUID(ID,id);
        tag.putString("Design",name);
        tag.putString("Dimension",player.serverLevel().dimension().location().toString());
        tag.putLong("Controller",be.getBlockPos().asLong());
        tag.putIntArray("Needed",needed);
        var list=refresh?inv.getItem(slot).copy():new ItemStack(MadCore.SHOPPING_LIST.get());
        list.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
        inv.setItem(slot,list);
        inv.setChanged();
        player.containerMenu.broadcastChanges();
        player.displayClientMessage(Component.literal(refresh?"Shopping list updated":"Shopping list added"),true);
        return true;
    }
    @Override public Component getName(ItemStack stack){
        String name=read(stack).getString("Design");
        return Component.literal(name.isBlank()?"Shopping List":"Shopping List — "+name);
    }
    @Override public void inventoryTick(ItemStack stack,Level level,Entity entity,int slot,boolean selected){
        if(!(entity instanceof ServerPlayer player)||player.tickCount%10!=0)return;
        refresh(stack,level);
    }
    static void refresh(ItemStack stack,Level level){
        var tag=read(stack);
        var design=designs.get(tag.getString("Design"));
        if(design==null||!tag.hasUUID(ID)){stack.setCount(0);return;}
        var pos=BlockPos.of(tag.getLong("Controller"));
        // A trip to another dimension or an unloaded site must never erase the list.
        if(!level.dimension().location().toString().equals(tag.getString("Dimension"))||!level.hasChunkAt(pos))return;
        var be=level.getBlockEntity(pos);
        int[] needed=be!=null&&be.getPersistentData().hasUUID(ID)
            &&tag.getUUID(ID).equals(be.getPersistentData().getUUID(ID))?design.remaining.apply(be):null;
        if(needed==null){stack.setCount(0);return;}
        if(!Arrays.equals(needed,tag.getIntArray("Needed"))){
            tag.putIntArray("Needed",needed);
            stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
        }
    }
    record Row(String name,String amount,int missing,java.util.function.Predicate<ItemStack> accepts){
        boolean ready(){return missing==0;}
    }
    record Checklist(String project,BlockPos site,List<Row> rows){
        int missing(ItemStack stack){
            if(stack.isEmpty())return 0;
            int total=0;
            for(var row:rows)if(!row.ready()&&row.accepts.test(stack))total+=row.missing;
            return total;
        }
    }
    // Both views use the same recipe order and the same per-slot allocation.
    static Checklist checklist(Player player,ItemStack list){
        if(player==null||!paper(list))return null;
        var tag=read(list);
        String name=tag.getString("Design");
        var design=designs.get(name);
        var needed=tag.getIntArray("Needed");
        if(design==null||needed.length!=design.rows.size())return null;
        var rows=new ArrayList<Row>(needed.length);
        var inv=player.getInventory();
        int[] used=new int[inv.getContainerSize()];
        for(int i=0;i<needed.length;i++){
            var row=design.rows.get(i);
            int have=0;
            for(int j=0;j<used.length&&have<needed[i];j++){
                var stack=inv.getItem(j);
                if(stack.isEmpty()||!row.accepts().test(stack))continue;
                int take=Math.min(needed[i]-have,stack.getCount()-used[j]);
                used[j]+=take;have+=take;
            }
            String amount=needed[i]==0?"deposited":have+"/"+needed[i];
            rows.add(new Row(row.name(),amount,needed[i]-have,row.accepts()));
        }
        return new Checklist(name,BlockPos.of(tag.getLong("Controller")),rows);
    }
    @SubscribeEvent public static void tooltip(ItemTooltipEvent e){
        var list=checklist(e.getEntity(),e.getItemStack());
        if(list==null)return;
        var tip=e.getToolTip();
        tip.add(Component.literal("Site "+list.site.toShortString()).withStyle(ChatFormatting.DARK_GRAY));
        for(var row:list.rows){
            tip.add(Component.literal((row.ready()?"✓ ":"□ ")+row.name+"  "+row.amount)
                .withStyle(row.ready()?ChatFormatting.GREEN:ChatFormatting.GRAY));
        }
        tip.add(Component.literal("Offhand: show list • Alt+Home: move HUD").withStyle(ChatFormatting.AQUA));
        tip.add(Component.literal("Main-hand right-click or drop to discard").withStyle(ChatFormatting.GRAY));
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        if(hand!=InteractionHand.MAIN_HAND)return InteractionResultHolder.pass(player.getItemInHand(hand));
        if(!level.isClientSide)player.setItemInHand(hand,ItemStack.EMPTY);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide);
    }
    @SubscribeEvent public static void block(PlayerInteractEvent.RightClickBlock e){
        if(e.getHand()!=InteractionHand.MAIN_HAND||!paper(e.getItemStack()))return;
        e.setCancellationResult(InteractionResult.PASS);
        e.setCanceled(true);
    }
    @SubscribeEvent public static void entity(PlayerInteractEvent.EntityInteract event){
        if(event.getHand()!=InteractionHand.MAIN_HAND||!paper(event.getItemStack()))return;
        event.setCancellationResult(InteractionResult.PASS);
        event.setCanceled(true);
    }
    @SubscribeEvent public static void entityAt(PlayerInteractEvent.EntityInteractSpecific event){
        if(event.getHand()!=InteractionHand.MAIN_HAND||!paper(event.getItemStack()))return;
        event.setCancellationResult(InteractionResult.PASS);
        event.setCanceled(true);
    }
    @SubscribeEvent public static void drop(EntityJoinLevelEvent e){
        if(e.getEntity() instanceof ItemEntity item&&paper(item.getItem())){
            item.discard();
            e.setCanceled(true);
        }
    }
}
