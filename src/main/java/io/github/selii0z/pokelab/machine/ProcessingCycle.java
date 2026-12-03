package io.github.selii0z.pokelab.machine;
/** Pure deterministic processing clock. No progress is banked while inputs or output space are missing. */
public final class ProcessingCycle {
    public static final int DURATION=200;
    private ProcessingCycle(){}
    public static int advance(int elapsed,boolean ready){return ready?Math.min(DURATION,Math.max(0,Math.min(DURATION,elapsed))+1):0;}
    public static boolean complete(int elapsed){return elapsed>=DURATION;}
    public static int restore(int elapsed){return Math.max(0,Math.min(DURATION-1,elapsed));}
}
