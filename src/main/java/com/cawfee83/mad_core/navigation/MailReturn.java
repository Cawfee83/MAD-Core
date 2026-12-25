package com.cawfee83.mad_core.navigation;

import java.util.*;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A mailbox is a service stop. After a visit, prefer a sheltered Home
 * position near the bed or controller. The profession still validates
 * footing, path, ownership and actual arrival. Never move items here. */
public final class MailReturn {
    private MailReturn(){}
    public static boolean near(BlockPos feet,BlockPos post){
        if(post==null)return false;
        int dx=feet.getX()-post.getX(),dz=feet.getZ()-post.getZ();
        return Math.abs(feet.getY()-post.getY())<=2&&Math.abs(dx)<=2&&Math.abs(dz)<=2;
    }
    public static List<BlockPos> destinations(ServerLevel level,AABB home,BlockPos bed,BlockPos controller,
                                               BlockPos post,Predicate<BlockPos> safe){
        List<BlockPos> inside=new ArrayList<>(),outside=new ArrayList<>(),compact=new ArrayList<>();
        Set<BlockPos> seen=new HashSet<>();
        for(BlockPos anchor:new BlockPos[]{bed,controller}){
            if(anchor==null)continue;
            for(int radius=1;radius<=2;radius++)for(int dy:new int[]{0,-1,1})
                for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){
                    if(Math.max(Math.abs(x),Math.abs(z))!=radius)continue;
                    BlockPos p=anchor.offset(x,dy,z);
                    if(!seen.add(p)||p.equals(bed)||p.equals(controller)
                        ||!home.contains(Vec3.atCenterOf(p))||!level.hasChunkAt(p)||!safe.test(p))continue;
                    if(near(p,post)){
                        // Tiny Home zones can lack a third row. Never park
                        // on the box or any adjoining interaction tile.
                        if(Math.abs(p.getX()-post.getX())==2||Math.abs(p.getZ()-post.getZ())==2)compact.add(p);
                    }else (level.canSeeSky(p)?outside:inside).add(p);
                }
        }
        inside.addAll(outside);
        if(inside.isEmpty())inside.addAll(compact);
        return inside;
    }
}
