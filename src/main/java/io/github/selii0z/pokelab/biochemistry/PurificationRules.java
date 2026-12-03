package io.github.selii0z.pokelab.biochemistry;
/** Deterministic processing. No yield multiplier, quality roll or genetic mutation. */
public final class PurificationRules {
    public static final int TICKS=300,COST=40,CAPACITY=20000,INPUTS=3,OUTPUT=3;
    private PurificationRules(){}
    public static int required(int slot){return switch(slot){case 0,2->1;case 1->4;default->0;};}
    public static boolean ready(int biomaterial,int fragments,int catalyst,boolean emptyOutput){
        return biomaterial>=required(0)&&fragments>=required(1)&&catalyst>=required(2)&&emptyOutput;
    }
    public static int advance(int progress,boolean paid){return Math.min(TICKS,Math.max(0,Math.min(TICKS,progress))+(paid?1:0));}
}
