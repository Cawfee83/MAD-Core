package com.cawfee83.mad_core.worker;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.network.chat.Component;

/** Controller-owned wardrobe. No migration or random roll on spawn. */
public final class WorkerStyle {
    private static final String KEY="MADWorkerStyles";
    private WorkerStyle(){}
    public static boolean brushing(Player player){
        return player.isShiftKeyDown()&&player.getMainHandItem().is(Items.BRUSH);
    }
    public static boolean alternate(BlockEntity home,int slot){
        return (home.getPersistentData().getInt(KEY)&(1<<slot))!=0;
    }
    /** Caller checks that this worker belongs to the controller and player. */
    public static boolean change(Player player,BlockEntity home,int slot){
        if(home.getLevel()!=player.level()||player.level().isClientSide||home.isRemoved()
            ||!brushing(player)||player.isSpectator()||!player.mayBuild())return alternate(home,slot);
        var data=home.getPersistentData();
        int bits=data.getInt(KEY)^(1<<slot);
        if(bits==0)data.remove(KEY);else data.putInt(KEY,bits);
        home.setChanged();
        boolean changed=alternate(home,slot);
        player.displayClientMessage(Component.literal(changed?"Alternate worker appearance":"Original worker appearance"),true);
        return changed;
    }
}
