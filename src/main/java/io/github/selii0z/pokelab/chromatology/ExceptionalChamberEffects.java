package io.github.selii0z.pokelab.chromatology;

/** Bounded cosmetic cadence. One controller, never one emitter per shell block. */
public final class ExceptionalChamberEffects {
    private ExceptionalChamberEffects(){}
    public static boolean particleTick(long tick,long position,boolean powered){
        return powered&&Math.floorMod(Math.floorMod(tick,4L)+Math.floorMod(position,4L),4L)==0;
    }
    public static boolean humTick(long tick,long position,boolean powered){
        return powered&&Math.floorMod(Math.floorMod(tick,160L)+Math.floorMod(position,160L),160L)==0;
    }
    public static boolean chimeTick(long tick,long position,boolean powered){
        return powered&&Math.floorMod(Math.floorMod(tick,320L)+Math.floorMod(position,320L),320L)==80;
    }
}
