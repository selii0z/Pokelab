package io.github.selii0z.pokelab.sound;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class LabSounds {
    private static final DeferredRegister<SoundEvent> EVENTS=DeferredRegister.create(Registries.SOUND_EVENT,"pokelab");
    private LabSounds(){}
    private static Supplier<SoundEvent> event(String name){
        return EVENTS.register(name,()->SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("pokelab",name)));
    }
    public static final Supplier<SoundEvent> GENERATOR=event("machine.generator");
    public static final Supplier<SoundEvent> SYNTHESIZER=event("machine.synthesizer");
    public static final Supplier<SoundEvent> CLEANER=event("machine.cleaner");
    public static final Supplier<SoundEvent> PURIFIER=event("machine.purifier");
    public static final Supplier<SoundEvent> EXTRACTOR=event("machine.extractor");
    public static final Supplier<SoundEvent> CRYSTALLIZER=event("machine.crystallizer");
    public static final Supplier<SoundEvent> FOSSIL=event("machine.fossil");
    public static final Supplier<SoundEvent> EXCEPTIONAL_HUM=event("machine.exceptional_hum");
    public static final Supplier<SoundEvent> EXCEPTIONAL_CHIME=event("machine.exceptional_chime");
    public static final Supplier<SoundEvent> START=event("machine.start");
    public static final Supplier<SoundEvent> COMPLETE=event("machine.complete");
    public static final Supplier<SoundEvent> SIGNAL=event("machine.signal");
    public static final Supplier<SoundEvent> CLICK=event("ui.click");
    public static void register(IEventBus bus){EVENTS.register(bus);}
    public static void play(Level level,BlockPos pos,Supplier<SoundEvent> sound,float volume,float pitch){
        if(!level.isClientSide)level.playSound(null,pos,sound.get(),SoundSource.BLOCKS,volume,pitch);
    }
    public static void ambient(Level level,BlockPos pos,boolean active,Supplier<SoundEvent> sound,float pitch){
        // Stagger the short, spatial sounds; reuse existing machine ticks and send only to nearby players.
        if(active && Math.floorMod(level.getGameTime()+pos.asLong(),160L)==0)
            play(level,pos,sound,0.22f,pitch);
    }
    public static void start(Level level,BlockPos pos,float pitch){play(level,pos,START,0.42f,pitch);}
    public static void complete(Level level,BlockPos pos,float pitch){play(level,pos,COMPLETE,0.55f,pitch);}
}
