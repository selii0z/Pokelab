package io.github.selii0z.pokelab.chromatology;
/** Fail-closed release policy. Mere registry presence is never approval. */
public final class ExceptionalProductionPolicy {
    private ExceptionalProductionPolicy(){}
    public enum Decision { DENIED, LOCKED, HELD, OUTPUT_FULL, UNRESEARCHED, UNAPPROVED, DEPENDENCIES, RAID_UNVERIFIED, MISSING, NO_POWER, READY }
    public record Checks(boolean access,boolean locked,boolean held,boolean outputEmpty,boolean researched,
                         boolean approved,boolean dependencies,boolean raidRequired,boolean raidVerified,
                         boolean eligibleInputs,boolean energyForTick){}
    public static Decision decide(Checks c){
        if(!c.access())return Decision.DENIED;
        if(c.locked())return Decision.LOCKED;
        if(c.held())return Decision.HELD;
        if(!c.outputEmpty())return Decision.OUTPUT_FULL;
        if(!c.researched())return Decision.UNRESEARCHED;
        if(!c.approved())return Decision.UNAPPROVED;
        if(!c.dependencies())return Decision.DEPENDENCIES;
        if(c.raidRequired()&&!c.raidVerified())return Decision.RAID_UNVERIFIED;
        if(!c.eligibleInputs())return Decision.MISSING;
        if(!c.energyForTick())return Decision.NO_POWER;
        return Decision.READY;
    }
    // No version-qualified recipe authorization exists in this development build.
    public static boolean enabled(){return false;}
}
