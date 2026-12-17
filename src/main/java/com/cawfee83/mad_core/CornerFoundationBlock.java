package com.cawfee83.mad_core;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.PushReaction;
public class CornerFoundationBlock extends Block {
    @Override public PushReaction getPistonPushReaction(net.minecraft.world.level.block.state.BlockState state){return PushReaction.BLOCK;}
    public CornerFoundationBlock(){super(Properties.copy(Blocks.STONE_BRICKS));}
}
