package io.github.selii0z.pokelab.chromatology;
import net.neoforged.neoforge.common.ModConfigSpec;
/** Survival defaults; administrators may disable production on their server. */
public final class ExceptionalChamberConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED, NATIVE_RAID_TEST;
    static {
        var b=new ModConfigSpec.Builder();
        b.comment("Experimental recipes: use only on a backed-up test world.").push("exceptionalCrystallization");
        ENABLED=b.comment("Allow exceptional recipes; requires qualified native ingredients.").define("enabled",true);
        NATIVE_RAID_TEST=b.comment("Allow native Raid Dens 0.11.7 output; actual raid resets follow the native configuration.").define("allowNativeRaidTest",true);
        b.pop();SPEC=b.build();
    }
    private ExceptionalChamberConfig(){}
}
