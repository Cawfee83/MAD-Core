package com.cawfee83.mad_core;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.*;

/** 8/16-wide transparent housing around an authentic 4/16 RS cable.
 * The six connection bits drive both multipart rendering and collision. */
public final class EncasedCableBlock extends Block implements EntityBlock {
    static final BooleanProperty POWERED=BooleanProperty.create("powered");
    private static final BooleanProperty[] SIDES=new BooleanProperty[6];
    private static final VoxelShape[] SHAPES=new VoxelShape[64];
    static {
        SIDES[Direction.DOWN.ordinal()]=BlockStateProperties.DOWN;
        SIDES[Direction.UP.ordinal()]=BlockStateProperties.UP;
        SIDES[Direction.NORTH.ordinal()]=BlockStateProperties.NORTH;
        SIDES[Direction.SOUTH.ordinal()]=BlockStateProperties.SOUTH;
        SIDES[Direction.WEST.ordinal()]=BlockStateProperties.WEST;
        SIDES[Direction.EAST.ordinal()]=BlockStateProperties.EAST;
        for(int mask=0;mask<64;mask++){
            VoxelShape shape=box(4,4,4,12,12,12);
            for(Direction d:Direction.values())if((mask&(1<<d.ordinal()))!=0){
                VoxelShape arm=switch(d){
                    case DOWN->box(4,0,4,12,4,12);
                    case UP->box(4,12,4,12,16,12);
                    case NORTH->box(4,4,0,12,12,4);
                    case SOUTH->box(4,4,12,12,12,16);
                    case WEST->box(0,4,4,4,12,12);
                    case EAST->box(12,4,4,16,12,12);
                };
                shape=Shapes.or(shape,arm);
            }
            SHAPES[mask]=shape.optimize();
        }
    }
    public EncasedCableBlock(){
        super(Properties.copy(Blocks.GLASS).noOcclusion().strength(0.7f).lightLevel(s->s.getValue(POWERED)?5:0));
        BlockState s=stateDefinition.any().setValue(POWERED,false);
        for(BooleanProperty p:SIDES)s=s.setValue(p,false);
        registerDefaultState(s);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
        b.add(POWERED);for(BooleanProperty p:SIDES)b.add(p);
    }
    static BlockState connected(BlockState s,LevelAccessor level,BlockPos pos){
        for(Direction d:Direction.values())s=s.setValue(SIDES[d.ordinal()],RsBridge.cableConnects(level,pos,d));
        return s;
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){
        return connected(defaultBlockState(),c.getLevel(),c.getClickedPos());
    }
    @Override public BlockState rotate(BlockState s,Rotation r){
        BlockState result=s;
        for(Direction d:Direction.values())result=result.setValue(SIDES[r.rotate(d).ordinal()],s.getValue(SIDES[d.ordinal()]));
        return result;
    }
    @Override public BlockState mirror(BlockState s,Mirror m){
        BlockState result=s;
        for(Direction d:Direction.values())result=result.setValue(SIDES[m.mirror(d).ordinal()],s.getValue(SIDES[d.ordinal()]));
        return result;
    }
    private static int mask(BlockState s){
        int mask=0;for(Direction d:Direction.values())if(s.getValue(SIDES[d.ordinal()]))mask|=1<<d.ordinal();return mask;
    }
    // Cull only the direction-tagged glass end rings at continuous
    // encased-to-encased joins. The arm side faces are not culled.
    @Override public boolean skipRendering(BlockState s,BlockState adjacent,Direction side){
        if(adjacent.is(this)&&s.getValue(SIDES[side.ordinal()])
            &&adjacent.getValue(SIDES[side.getOpposite().ordinal()]))return true;
        return super.skipRendering(s,adjacent,side);
    }
    @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return SHAPES[mask(s)];}
    @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return SHAPES[mask(s)];}
    @Override public PushReaction getPistonPushReaction(BlockState s){return PushReaction.BLOCK;}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new EncasedCableEntity(p,s);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> type){
        return l.isClientSide?null:(world,p,state,be)->{if(be instanceof EncasedCableEntity cable)cable.tick();};
    }
    @Override public BlockState updateShape(BlockState s,Direction side,BlockState adjacent,LevelAccessor l,BlockPos p,BlockPos q){
        return s.setValue(SIDES[side.ordinal()],RsBridge.cableConnects(l,p,side));
    }
    @Override public void neighborChanged(BlockState s,Level l,BlockPos p,Block block,BlockPos from,boolean moving){
        if(l.getBlockEntity(p) instanceof EncasedCableEntity cable)cable.refreshConnections();
    }
    @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,net.minecraft.world.entity.LivingEntity placer,net.minecraft.world.item.ItemStack stack){
        if(l instanceof ServerLevel){
            if(l.getBlockEntity(p) instanceof EncasedCableEntity cable)cable.refreshConnections();
            // RS's ordinary CableBlock recalculates its connection state here.
            l.updateNeighborsAt(p,this);
        }
    }
    @Override public void onRemove(BlockState old,Level l,BlockPos p,BlockState next,boolean moving){
        if(old.getBlock()!=next.getBlock()&&l.getBlockEntity(p) instanceof EncasedCableEntity cable)cable.detach();
        super.onRemove(old,l,p,next,moving);
    }
}
