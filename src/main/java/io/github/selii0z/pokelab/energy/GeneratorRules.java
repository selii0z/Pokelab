package io.github.selii0z.pokelab.energy;
public final class GeneratorRules {
    public static final int CAPACITY=100000,RATE=40,BURN_TICKS=800,OUTPUT=80,SLOTS=4;
    public static final int BLOCK_TICKS=8000,LAVA_TICKS=20000,MAX_BURN=LAVA_TICKS,TANK=8000,RETURN_SLOT=SLOTS,MAX_REMAINING=MAX_BURN+SLOTS*64*BLOCK_TICKS+8*LAVA_TICKS;
    private GeneratorRules(){}
    public static int remaining(int burn,int queued){return Math.clamp(burn,0,BURN_TICKS)+Math.clamp(queued,0,SLOTS*64)*BURN_TICKS;}
    public static int total(int burn,int queuedTicks,int lava){return Math.clamp(burn,0,MAX_BURN)+Math.clamp(queuedTicks,0,SLOTS*64*BLOCK_TICKS)+Math.clamp(lava,0,TANK)/1000*LAVA_TICKS;}
    public static boolean room(int stored){return stored>=0&&stored<=CAPACITY-RATE;}
    public static int seconds(int ticks){return (Math.max(0,ticks)+19)/20;}
    public static int low(int value){return value&65535;}
    public static int high(int value){return value>>>16;}
    public static int join(int low,int high){return (low&65535)|((high&65535)<<16);}
}
