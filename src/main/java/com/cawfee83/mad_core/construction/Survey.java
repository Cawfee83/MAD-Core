package com.cawfee83.mad_core.construction;

import java.util.*;
import java.util.function.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import com.cawfee83.mad_core.construction.ConstructionMenu.Site;

/** Only remember controller addresses. Always resolve the live project before scanning. */
public final class Survey {
    public static final int PLACEMENT_RADIUS=32;
    public static final int PLACEMENT_LIMIT_SQR=PLACEMENT_RADIUS*PLACEMENT_RADIUS;
    public static final int SUPPORT_DEPTH=16;
    record Column(BlockPos top,int depth){}
    private final List<Column> gaps=new ArrayList<>();
    int suggested;
    public final BlockEntity source;
    public final Set<BlockPos> blocked=new LinkedHashSet<>();
    private BlockPos low,high;
    public Survey(BlockEntity source){this.source=source;}
    public void reset(){
        blocked.clear();gaps.clear();suggested=0;low=high=null;
    }
    public void footprint(Collection<BlockPos> cells,int floor){
        for(var p:cells){
            low=low==null?new BlockPos(p.getX(),floor,p.getZ()):
                new BlockPos(Math.min(low.getX(),p.getX()),floor,Math.min(low.getZ(),p.getZ()));
            high=high==null?new BlockPos(p.getX(),floor,p.getZ()):
                new BlockPos(Math.max(high.getX(),p.getX()),floor,Math.max(high.getZ(),p.getZ()));
        }
    }
    /** Only the lowest foundation cell in each column bears on terrain. */
    public void suggest(Map<BlockPos,net.minecraft.world.level.block.state.BlockState> cells,int floor,Collection<BlockPos> marks){
        var bases=new LinkedHashMap<BlockPos,BlockPos>();
        cells.forEach((p,state)->{
            if(p.getY()<=floor&&!state.isAir()&&!state.is(net.minecraft.tags.BlockTags.LEAVES)
                &&!state.is(net.minecraft.world.level.block.Blocks.WATER))
                bases.merge(new BlockPos(p.getX(),floor,p.getZ()),p,(a,b)->a.getY()<b.getY()?a:b);
        });
        suggestBelow(bases.values(),marks);
    }
    /** Suggestions never enter the obstruction set or the build plan. */
    public void suggestBelow(Collection<BlockPos> bases,Collection<BlockPos> marks){
        var level=source.getLevel();
        if(level==null)return;
        for(var base:bases){
            int depth=0;
            while(depth<SUPPORT_DEPTH){
                var p=base.below(depth+1);
                if(level.isOutsideBuildHeight(p)||!level.hasChunkAt(p)||!level.getWorldBorder().isWithinBounds(p))break;
                if(!p.equals(source.getBlockPos())&&!marks.contains(p)){
                    var state=level.getBlockState(p);
                    if(state.hasBlockEntity()||state.is(net.minecraft.world.level.block.Blocks.LAVA))break;
                    if(!state.isAir()&&!state.is(net.minecraft.world.level.block.Blocks.WATER)
                        &&!PrefabTerrain.cover(state)&&!state.getCollisionShape(level,p).isEmpty())break;
                }
                depth++;
            }
            if(depth>0){
                gaps.add(new Column(base.below(),depth));
                suggested+=depth;
            }
        }
    }
    public static void pickup(ServerPlayer player,Site site){
        if(!site.valid(player)){
            player.displayClientMessage(Component.literal("Check ownership and controller access."),true);
            return;
        }
        var source=site.survey().source;
        var level=player.serverLevel();
        var pos=source.getBlockPos();
        if(!site.kit().empty()){
            player.displayClientMessage(Component.literal("Remove all materials from the construction kit first."),true);
            return;
        }
        var item=new ItemStack(source.getBlockState().getBlock());
        if(item.isEmpty()||!level.removeBlock(pos,false))return;
        player.getInventory().placeItemBackInInventory(item);
        update(player,site);
    }
    private record Resolver(Predicate<BlockEntity> matches,BiFunction<ServerPlayer,BlockEntity,Site> create){}
    private static final List<Resolver> resolvers=new java.util.concurrent.CopyOnWriteArrayList<>();
    public static void register(Predicate<BlockEntity> matches,BiFunction<ServerPlayer,BlockEntity,Site> create){
        resolvers.add(new Resolver(matches,create));
    }
    private static final String KEY="MADConstructionSites:";
    private static String key(ServerPlayer p){return KEY+p.serverLevel().dimension().location();}
    private static final Map<UUID,Map<BlockPos,Site>> active=new HashMap<>();
    static void watch(ServerPlayer p,Site site){
        var pos=site.survey().source.getBlockPos();
        var tag=p.getPersistentData();
        var addresses=tag.getLongArray(key(p));
        if(Arrays.stream(addresses).noneMatch(a->a==pos.asLong())){
            var next=Arrays.copyOf(addresses,addresses.length+1);
            next[addresses.length]=pos.asLong();
            tag.putLongArray(key(p),next);
        }
        active.computeIfAbsent(p.getUUID(),id->new HashMap<>()).put(pos,site);
        update(p,site);
    }
    private Markers last;
    static void update(ServerPlayer p,Site site){
        var s=site.survey();
        boolean show=site.valid(p)&&(site.visible()||site.supportsVisible())&&site.status()!=ConstructionMenu.Status.REFUND&&s.low!=null;
        var packet=new Markers(s.source.getBlockPos(),show?s.low:null,show?s.high:null,show&&site.visible(),
            show&&site.visible()?List.copyOf(s.blocked):List.of(),show&&site.supportsVisible()?List.copyOf(s.gaps):List.of());
        if(!packet.equals(s.last)){
            PacketDistributor.sendToPlayer(p,packet);
            s.last=packet;
        }
    }
    private static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0)return;
        var level=p.serverLevel();
        var tag=p.getPersistentData();
        if(!tag.contains(key(p))&&!active.containsKey(p.getUUID()))return;
        var addresses=tag.getLongArray(key(p));
        var cache=active.get(p.getUUID());
        if(cache!=null)cache.values().removeIf(s->s.survey().source.getLevel()!=level||!s.valid(p));
        if(addresses.length==0)return;
        int kept=0;
        for(long address:addresses){
            var pos=BlockPos.of(address);
            if(!pos.closerToCenterThan(p.position(),64)||!level.hasChunkAt(pos)){
                addresses[kept++]=address;continue;
            }
            var source=level.getBlockEntity(pos);
            var resolver=source==null?null:resolvers.stream().filter(r->r.matches.test(source)).findFirst().orElse(null);
            if(resolver==null){
                PacketDistributor.sendToPlayer(p,new Markers(pos,null,null,false,List.of(),List.of()));
                continue;
            }
            addresses[kept++]=address;
            var site=active.computeIfAbsent(p.getUUID(),id->new HashMap<>()).computeIfAbsent(pos,k->resolver.create.apply(p,source));
            update(p,site);
        }
        if(kept!=addresses.length)tag.putLongArray(key(p),Arrays.copyOf(addresses,kept));
    }
    private static void protect(BlockEvent.BreakEvent event){
        var be=event.getLevel().getBlockEntity(event.getPos());
        if(be!=null&&resolvers.stream().anyMatch(r->r.matches.test(be))){
            event.setCanceled(true);
            event.getPlayer().displayClientMessage(Component.literal("Empty the kit, then sneak + right-click the controller."),true);
        }
    }
    public static void init(net.neoforged.bus.api.IEventBus bus){
        bus.addListener(Survey::network);
        var events=net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        events.addListener(Survey::tick);
        events.addListener(Survey::protect);
        events.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e)->{
            if(e.getEntity() instanceof ServerPlayer p)active.remove(p.getUUID());
        });
        events.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e)->active.clear());
    }
    private static void network(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent e){
        e.registrar("2").playToClient(Markers.TYPE,StreamCodec.ofMember(Markers::write,Markers::read),
            (packet,ctx)->ctx.enqueueWork(()->SiteOverlay.receive(packet)));
    }
    record Markers(BlockPos root,BlockPos low,BlockPos high,boolean outline,List<BlockPos> blocks,List<Column> gaps) implements CustomPacketPayload {
        static final Type<Markers> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("mad_core","site_markers"));
        public Type<Markers> type(){return TYPE;}
        void write(FriendlyByteBuf b){
            b.writeBlockPos(root);b.writeBoolean(low!=null);
            if(low!=null){b.writeBlockPos(low);b.writeBlockPos(high);b.writeBoolean(outline);
                b.writeCollection(blocks,(buf,pos)->buf.writeBlockPos(pos));
                b.writeCollection(gaps,(buf,c)->{buf.writeBlockPos(c.top());buf.writeByte(c.depth());});
            }
        }
        static Markers read(FriendlyByteBuf b){
            var root=b.readBlockPos();
            return b.readBoolean()?new Markers(root,b.readBlockPos(),b.readBlockPos(),b.readBoolean(),b.readList(buf->buf.readBlockPos()),
                b.readList(buf->new Column(buf.readBlockPos(),buf.readUnsignedByte()))):
                new Markers(root,null,null,false,List.of(),List.of());
        }
    }
}
