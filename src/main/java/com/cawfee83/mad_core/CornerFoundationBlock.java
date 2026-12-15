package com.cawfee83.mad_core;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.PushReaction;
public class CornerFoundationBlock extends Block {
    public CornerFoundationBlock(){super(Properties.ofFullCopy(Blocks.STONE_BRICKS).pushReaction(PushReaction.BLOCK));}
}
