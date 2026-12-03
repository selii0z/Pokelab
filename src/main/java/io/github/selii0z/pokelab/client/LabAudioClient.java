package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.sound.AudioConfig;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

@EventBusSubscriber(modid="pokelab",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.GAME)
public final class LabAudioClient {
    @SubscribeEvent public static void scale(PlaySoundEvent event){
        var s=event.getSound();
        if(!(s instanceof SimpleSoundInstance)||!s.getLocation().getNamespace().equals("pokelab"))return;
        String p=s.getLocation().getPath();
        double gain;
        if(p.startsWith("ui."))gain=AudioConfig.INTERFACE.get();
        else if(p.equals("machine.start")||p.equals("machine.complete")||p.equals("machine.signal"))gain=AudioConfig.SIGNALS.get();
        else if(p.startsWith("machine."))gain=AudioConfig.AMBIENCE.get();
        else return;
        if(gain<=0){event.setSound(null);return;}
        if(gain>=1)return;
        // Do not call getVolume/getPitch until vanilla has resolved the sound resource.
        event.setSound(new Scaled(s,(float)gain));
    }
    private record Scaled(SoundInstance delegate,float gain) implements SoundInstance {
        public ResourceLocation getLocation(){return delegate.getLocation();}
        public WeighedSoundEvents resolve(SoundManager manager){return delegate.resolve(manager);}
        public Sound getSound(){return delegate.getSound();}
        public SoundSource getSource(){return delegate.getSource();}
        public boolean isLooping(){return delegate.isLooping();}
        public boolean isRelative(){return delegate.isRelative();}
        public int getDelay(){return delegate.getDelay();}
        public float getVolume(){return delegate.getVolume()*gain;}
        public float getPitch(){return delegate.getPitch();}
        public double getX(){return delegate.getX();}
        public double getY(){return delegate.getY();}
        public double getZ(){return delegate.getZ();}
        public Attenuation getAttenuation(){return delegate.getAttenuation();}
        public boolean canStartSilent(){return delegate.canStartSilent();}
        public boolean canPlaySound(){return delegate.canPlaySound();}
    }
}
