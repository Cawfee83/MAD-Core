package com.cawfee83.mad_core.construction;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import static net.minecraft.world.level.block.Blocks.*;

/** Shared site policy. Check ownership, bounds, markers and structural constraints in the caller. */
public final class PrefabTerrain {
    private PrefabTerrain(){}
    public static boolean fieldCrop(BlockState state){
        return !state.hasBlockEntity()&&state.getFluidState().isEmpty()
            &&!(state.getBlock() instanceof DoublePlantBlock)
            &&(state.getBlock() instanceof CropBlock||state.is(net.minecraft.tags.BlockTags.CROPS));
    }
    public static boolean vegetation(BlockState s){
        if(s.hasBlockEntity()||!s.getFluidState().isEmpty()||s.getBlock() instanceof CropBlock
            ||s.is(net.minecraft.tags.BlockTags.CROPS))return false;
        return s.is(Blocks.SNOW)||s.is(Blocks.SHORT_GRASS)||s.is(Blocks.TALL_GRASS)
            ||s.is(Blocks.FERN)||s.is(Blocks.LARGE_FERN)||s.is(Blocks.DEAD_BUSH)
            ||s.is(Blocks.PINK_PETALS)||s.is(Blocks.VINE)||s.is(Blocks.MOSS_CARPET)
            ||s.getBlock() instanceof FlowerBlock||s.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS)
            ||s.is(net.minecraft.tags.BlockTags.TALL_FLOWERS);
    }
    public static boolean cover(BlockState s){return vegetation(s)||fieldCrop(s);}

    /** Ground left in place. Only a closed floor can bridge an irrigation hole. */
    public static boolean supports(Level l,BlockPos p,boolean bridge){
        if(l.isOutsideBuildHeight(p)||!l.hasChunkAt(p))return false;
        var s=l.getBlockState(p);
        if(!s.getFluidState().isEmpty())return bridge&&terrain(l,p,s,true)==SOURCE;
        return s.is(FARMLAND)||s.is(DIRT_PATH)||s.is(MUD)||s.isFaceSturdy(l,p,Direction.UP);
    }

    // Append only. Codes 0..5 and 6..13 belong to old saves and farmland moisture.
    private static final int SOURCE=14;
    private static final List<Block> SOILS=List.of(DIRT_PATH,COARSE_DIRT,ROOTED_DIRT,PODZOL,MYCELIUM,MUD,MOSS_BLOCK,ANDESITE,DIORITE,GRANITE,DEEPSLATE);
    public static int terrain(Level level,BlockPos pos,BlockState old,boolean floor){
        if(old.isAir())return 0;
        if(old.hasBlockEntity())return -1;
        if(old.is(WATER)){
            if(!floor||!old.getFluidState().isSource())return -1;
            var below=pos.below();
            if(level.isOutsideBuildHeight(below)||!level.hasChunkAt(below))return -1;
            var support=level.getBlockState(below);
            return support.getFluidState().isEmpty()&&support.isFaceSturdy(level,below,Direction.UP)?SOURCE:-1;
        }
        if(!old.getFluidState().isEmpty())return -1;
        if(vegetation(old)||fieldCrop(old))return 0;
        if(!floor)return -1;
        if(old.is(FARMLAND))return 6+old.getValue(FarmBlock.MOISTURE);
        int extra=SOILS.indexOf(old.getBlock());
        return extra>=0?SOURCE+1+extra:TERRAIN.indexOf(old.getBlock());
    }
    public static BlockState restoreFloor(int code){
        if(code==SOURCE)return WATER.defaultBlockState();
        if(code>SOURCE)return SOILS.get(code-SOURCE-1).defaultBlockState();
        if(code>=6&&code<=13)return FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE,code-6);
        return TERRAIN.get(code).defaultBlockState();
    }

    private static void collect(List<ItemStack> stacks,ItemStack drop){
        for(var stack:stacks){
            if(drop.isEmpty())return;
            if(!ItemStack.isSameItemSameComponents(stack,drop))continue;
            int amount=Math.min(drop.getCount(),stack.getMaxStackSize()-stack.getCount());
            if(amount>0){stack.grow(amount);drop.shrink(amount);}
        }
        while(!drop.isEmpty())stacks.add(drop.split(drop.getMaxStackSize()));
    }
    private static final List<Block> TERRAIN=List.of(AIR,DIRT,GRASS_BLOCK,STONE,GRAVEL,SAND);

    // Older animal buildings and cottages stored grass first, then dirt.
    private static int swap(int code){return code==1?2:code==2?1:code;}
    public static int barnCode(Level l,BlockPos p,BlockState s){return swap(terrain(l,p,s,true));}
    public static BlockState restoreBarn(int code){return restoreFloor(swap(code));}

    /** Snapshot loot before suppressed writes. Run once only after successful assembly. */
    public static Runnable prepare(ServerLevel l,Player player,Collection<BlockPos> cells,boolean undo){
        return prepare(l,player,cells,undo,player.blockPosition());
    }
    public static Runnable prepare(ServerLevel l,Player player,Collection<BlockPos> cells,boolean undo,BlockPos destination){
        if(undo)return ()->{};
        var stacks=new ArrayList<ItemStack>();
        for(var pos:cells){
            var state=l.getBlockState(pos);
            if(fieldCrop(state))for(var drop:Block.getDrops(state,l,pos,null,player,ItemStack.EMPTY))collect(stacks,drop);
        }
        return ()->stacks.forEach(stack->Block.popResource(l,destination,stack));
    }
}
