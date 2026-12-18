package com.cawfee83.mad_core;

import com.refinedmods.refinedstorage.api.network.INetwork;
import com.refinedmods.refinedstorage.api.network.node.INetworkNode;
import com.refinedmods.refinedstorage.api.network.node.INetworkNodeProxy;
import com.refinedmods.refinedstorage.api.network.security.Permission;
import com.refinedmods.refinedstorage.api.util.Action;
import com.refinedmods.refinedstorage.apiimpl.API;
import com.refinedmods.refinedstorage.apiimpl.network.node.NetworkNode;
import com.refinedmods.refinedstorage.capability.NetworkNodeProxyCapability;
import com.refinedmods.refinedstorage.util.NetworkUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;

/** Loaded only if RS is installed; core owns all machine state and ticks. */
final class RsBridge implements RsAccess {
    private static final ResourceLocation NODE_ID = new ResourceLocation(MadCore.MOD_ID,"encased_cable");
    private final net.minecraft.world.level.block.entity.BlockEntity be;
    private static final java.util.Map<ServerLevel,java.util.Map<BlockPos,java.lang.ref.WeakReference<net.minecraft.world.level.block.entity.BlockEntity>>> loaded=new java.util.WeakHashMap<>();
    private static java.util.Map<BlockPos,java.lang.ref.WeakReference<net.minecraft.world.level.block.entity.BlockEntity>> devices(ServerLevel l){return loaded.computeIfAbsent(l,k->new java.util.HashMap<>());}
    private Node client;
    // onLoad may run before the block entity is visible to an RS graph scan.
    private static final int[] ATTACH_RETRIES={1,5,20,60,200};
    private boolean detached;
    private int attachAttempt=ATTACH_RETRIES.length;
    private long attachTime;
    private final LazyOptional<INetworkNodeProxy<Node>> proxy=LazyOptional.of(()->this::node);
    private RsBridge(net.minecraft.world.level.block.entity.BlockEntity be) { this.be=be; }
    static RsAccess create(net.minecraft.world.level.block.entity.BlockEntity be) { return new RsBridge(be); }
    static void register() {
        API.instance().getNetworkNodeRegistry().add(NODE_ID,(tag,level,pos)->{
            Node n=new Node(level,pos); n.read(tag); return n;
        });
    }
    private Node node() {
        Level level=be.getLevel();BlockPos pos=be.getBlockPos();
        if(!(level instanceof ServerLevel server)) {
            if(client==null)client=new Node(level,pos);return client;
        }
        var manager=API.instance().getNetworkNodeManager(server);
        INetworkNode old=manager.getNode(pos);
        if(old instanceof Node n)return n;
        Node n=new Node(level,pos);manager.setNode(pos,n);manager.markForSaving();return n;
    }
    @Override public void attach() {
        if(!(be.getLevel() instanceof ServerLevel server))return;
        if(!(be instanceof EncasedCableEntity))devices(server).put(be.getBlockPos().immutable(),new java.lang.ref.WeakReference<>(be));
        Node n=node();
        attachTime=server.getGameTime();attachAttempt=0;
    }
    private void refreshAttachment(Node n){
        if(attachAttempt>=ATTACH_RETRIES.length||!(be.getLevel() instanceof ServerLevel server))return;
        // Retry only orphan nodes, not networks that are intentionally off
        // or short of energy. Never periodically rebuild healthy networks.
        if(n.getNetwork()!=null){attachAttempt=ATTACH_RETRIES.length;return;}
        if(server.getGameTime()-attachTime<ATTACH_RETRIES[attachAttempt])return;
        if(be.isRemoved()||!server.hasChunkAt(be.getBlockPos())||server.getBlockEntity(be.getBlockPos())!=be)return;
        attachAttempt++; // advance before invalidation to prevent reentry
        var networks=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<INetwork,Boolean>());
        for(Direction side:Direction.values()){
            BlockPos p=be.getBlockPos().relative(side);
            if(!server.hasChunkAt(p))continue;
            INetworkNode adjacent=NetworkUtils.getNodeFromBlockEntity(server.getBlockEntity(p));
            INetwork net=adjacent==null?null:adjacent.getNetwork();
            if(net!=null)networks.add(net);
        }
        for(INetwork net:networks)net.getNodeGraph().invalidate(Action.PERFORM,net.getLevel(),net.getPosition());
        if(n.getNetwork()!=null)attachAttempt=ATTACH_RETRIES.length;
    }
    @Override public void detach() {
        if(detached)return;
        detached=true;
        proxy.invalidate();
        attachAttempt=ATTACH_RETRIES.length;
        if(!(be.getLevel() instanceof ServerLevel server))return;
        var registered=devices(server).get(be.getBlockPos());if(registered!=null&&registered.get()==be)devices(server).remove(be.getBlockPos());
        var manager=API.instance().getNetworkNodeManager(server);
        INetworkNode n=manager.getNode(be.getBlockPos()); if(!(n instanceof Node))return;
        INetwork net=n.getNetwork();manager.removeNode(be.getBlockPos());manager.markForSaving();
        if(net!=null)net.getNodeGraph().invalidate(Action.PERFORM,net.getLevel(),net.getPosition());
    }
    @Override public boolean powered() { Node n=node();refreshAttachment(n);return n.powered(); }
    static boolean cableConnects(net.minecraft.world.level.LevelAccessor level,BlockPos origin,Direction side){
        BlockPos p=origin.relative(side);
        if(!level.hasChunkAt(p))return false;
        var other=level.getBlockEntity(p);
        if(other==null||other.isRemoved())return false;
        Direction toward=side.getOpposite();
        return other.getCapability(NetworkNodeProxyCapability.NETWORK_NODE_PROXY_CAPABILITY,toward).map(proxy->{
            INetworkNode node=proxy.getNode();
            return node!=null&&node.canReceive(toward)
                &&(!(node instanceof com.refinedmods.refinedstorage.api.network.node.ICoverable)||node.canConduct(toward));
        }).orElse(false);
    }
    @Override public java.util.List<net.minecraft.world.level.block.entity.BlockEntity> peers(){
        if(!(be.getLevel() instanceof ServerLevel server))return java.util.List.of();
        Node own=node();INetwork network=own.getNetwork();
        if(network==null||!own.powered())return java.util.List.of();
        var manager=API.instance().getNetworkNodeManager(server);
        var result=new java.util.ArrayList<net.minecraft.world.level.block.entity.BlockEntity>();
        var it=devices(server).entrySet().iterator();
        while(it.hasNext()){
            var entry=it.next();BlockPos pos=entry.getKey();var other=entry.getValue().get();
            if(other==null||other.isRemoved()||!server.hasChunkAt(pos)||server.getBlockEntity(pos)!=other){it.remove();continue;}
            if(other==be)continue;
            INetworkNode candidate=manager.getNode(pos);
            if(candidate instanceof Node&&candidate.getNetwork()==network)result.add(other);
        }
        return result;
    }
    @Override public boolean allowed(Player p) {
        INetwork net=node().getNetwork();return net==null || net.getSecurityManager().hasPermission(Permission.MODIFY,p);
    }
    @Override public InteractionResult modify(Player p,Runnable action) {
        return NetworkUtils.attemptModify(be.getLevel(),be.getBlockPos(),p,action);
    }
    @Override public ItemStack extract(ItemStack stack,int count,boolean simulate) {
        INetwork net=node().getNetwork();
        return net==null||!powered()?ItemStack.EMPTY:net.extractItem(stack,count,simulate?Action.SIMULATE:Action.PERFORM);
    }
    @Override public int count(ItemStack stack) {
        INetwork net=node().getNetwork();
        return net==null||!powered()?0:Math.max(0,net.getItemStorageCache().getList().getCount(stack));
    }
    @Override public ItemStack simulateInsert(ItemStack stack) {
        INetwork net=node().getNetwork();
        return net==null||!powered()?stack:net.insertItem(stack,stack.getCount(),Action.SIMULATE);
    }
    @Override public ItemStack insert(ItemStack stack) {
        INetwork net=node().getNetwork();
        return net==null||!powered()?stack:net.insertItem(stack,stack.getCount(),Action.PERFORM);
    }
    @Override public <T> LazyOptional<T> capability(Capability<T> cap,Direction side) {
        return !detached&&cap==NetworkNodeProxyCapability.NETWORK_NODE_PROXY_CAPABILITY?proxy.cast():LazyOptional.empty();
    }
    @Override public void invalidate() { proxy.invalidate(); }
    private static final class Node extends NetworkNode {

        Node(Level level,BlockPos pos){super(level,pos);}
        @Override public ResourceLocation getId(){return NODE_ID;}
        boolean powered(){return canUpdate();}
        @Override public int getEnergyUsage(){
            if(!level.hasChunkAt(pos))return 0;
            var be=level.getBlockEntity(pos);
            if(be instanceof EncasedCableEntity)return com.refinedmods.refinedstorage.RS.SERVER_CONFIG.getCable().getUsage();
            return 1;
        }
    }
}
