package com.cawfee83.mad_core.audio;

import com.cawfee83.mad_core.MadCore;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Voice follows the saved appearance, never a temporary entity ID or a display name. */
public final class WorkerAudio {
    private WorkerAudio(){}
    public static final SoundSource VOICE=SoundSource.VOICE;
    public enum Role { FARMER, FORESTER, SHEPHERD, ANGLER, KEEPER, RANCHER, SWINE, COMPOSTER,
        MINER, PIP, HAZEL, JASPER, CLOVER }

    private static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(Registries.SOUND_EVENT,MadCore.MOD_ID);
    private static Supplier<SoundEvent> cue(String name,int range){
        return SOUNDS.register(name,()->SoundEvent.createFixedRangeEvent(
            ResourceLocation.fromNamespaceAndPath(MadCore.MOD_ID,name),range));
    }
    /** Add a role and matching _base and _alt resources for automatic replies.
     * Modules can also supply their own paired work cues. */
    public record Pair(Supplier<SoundEvent> original,Supplier<SoundEvent> alternate){
        public SoundEvent select(boolean changed){return (changed?alternate:original).get();}
    }
    private static final EnumMap<Role,Pair> REPLIES=new EnumMap<>(Role.class);
    private static final List<Supplier<SoundEvent>> BELLOWS=List.of(
        cue("ram_hup",5),cue("ram_heh",5),cue("ram_hah",5),cue("ram_hop",5),cue("ram_phew",5));
    private static final Supplier<SoundEvent> WHISTLE=cue("angler_whistle",12),THROAT=cue("angler_throat",12);
    private static final Pair PIPE=new Pair(cue("pipe_low",6),cue("pipe_high",6));
    public static void register(IEventBus bus){
        for(var role:Role.values()){
            String name=role.name().toLowerCase(Locale.ROOT);
            REPLIES.put(role,new Pair(cue(name+"_base",6),cue(name+"_alt",6)));
        }
        SOUNDS.register(bus);
    }
    // Preserve original event IDs, subtitles and resource pack overrides.
    public static SoundEvent bellows(boolean alt,int index,Supplier<SoundEvent> original){
        return (alt?BELLOWS.get(index):original).get();
    }
    public static SoundEvent angler(boolean alt,boolean whistle,Supplier<SoundEvent> original){
        return (alt?(whistle?WHISTLE:THROAT):original).get();
    }
    public static void puff(ServerLevel level,LivingEntity worker,boolean alt){
        if(!worker.isSilent()&&!worker.isSleeping())
            level.playSound(null,worker.getX(),worker.getEyeY(),worker.getZ(),PIPE.select(alt),VOICE,.14f,1f);
    }
    /** One per transient worker. No polling, no new ambient noise. */
    public static final class Reply {
        private long next;
        public void play(LivingEntity worker,Role role,boolean alt){
            if(!(worker.level() instanceof ServerLevel level)||worker.isSleeping()||worker.isSilent()
                    ||level.getGameTime()<next)return;
            next=level.getGameTime()+60;
            level.playSound(null,worker.getX(),worker.getEyeY(),worker.getZ(),REPLIES.get(role).select(alt),VOICE,.19f,1f);
        }
    }
}
