package io.github.selii0z.pokelab.chromatology;
import net.neoforged.neoforge.common.ModConfigSpec;
/** Explicit world/server opt-in; production is off on existing worlds by default. */
public final class ExceptionalChamberConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED, NATIVE_RAID_TEST;
    static {
        var b=new ModConfigSpec.Builder();
        b.comment("Experimental recipes: use only on a backed-up test world.").push("exceptionalCrystallization");
        ENABLED=b.comment("Permit provisional two-hour SAPHXR recipes; requires qualified native ingredients.").define("enabled",false);
        NATIVE_RAID_TEST=b.comment("Allow native Raid Dens 0.11.7 crystal output for testing; verify reset configuration and gameplay separately.").define("allowNativeRaidTest",false);
        b.pop();SPEC=b.build();
    }
    private ExceptionalChamberConfig(){}
}
