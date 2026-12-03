package io.github.selii0z.pokelab.genetics;
public final class OptimizationRules {
    public static final int LIMIT=3,MAX_IV=31,STATS=6,MAX_RECORDS=100000;
    private OptimizationRules(){}
    public static int clamp(int count){return Math.max(0,Math.min(LIMIT,count));}
    public static int used(int ledger,int marker){return Math.max(clamp(ledger),clamp(marker));}
    public static boolean canApply(int stat,int iv,int used){return stat>=0&&stat<STATS&&iv>=0&&iv<MAX_IV&&used>=0&&used<LIMIT;}
    public static int next(int iv){return iv>=0&&iv<MAX_IV?iv+1:iv;}
}
