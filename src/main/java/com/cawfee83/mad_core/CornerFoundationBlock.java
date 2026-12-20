package com.cawfee83.mad_core;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.PushReaction;
public class CornerFoundationBlock extends Block {
    public CornerFoundationBlock() {
        // The inset sides expose neighboring faces between the full-width rims.
        super(Properties.ofFullCopy(Blocks.STONE_BRICKS).noOcclusion().pushReaction(PushReaction.BLOCK));
    }
}
