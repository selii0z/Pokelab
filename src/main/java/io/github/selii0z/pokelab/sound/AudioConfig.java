package io.github.selii0z.pokelab.sound;
import net.neoforged.neoforge.common.ModConfigSpec;
public final class AudioConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue AMBIENCE, SIGNALS, INTERFACE;
    static {
        var b=new ModConfigSpec.Builder();
        AMBIENCE=b.translation("pokelab.config.ambience").defineInRange("ambience",0.55,0.0,1.0);
        SIGNALS=b.translation("pokelab.config.signals").defineInRange("signals",0.8,0.0,1.0);
        INTERFACE=b.translation("pokelab.config.interface").defineInRange("interface",0.65,0.0,1.0);
        SPEC=b.build();
    }
    private AudioConfig(){}
}
