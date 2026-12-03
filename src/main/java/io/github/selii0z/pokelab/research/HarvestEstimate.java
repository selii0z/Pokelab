package io.github.selii0z.pokelab.research;
import io.github.selii0z.pokelab.paleontology.CleaningRules;
/** Independent sediment rolls, no guarantee of a drop. Uses the actual cleaning rule. */
public final class HarvestEstimate {
    public static final int TAB=16,SWITCH=121,MINUS=122,PLUS=123,MINUS_LARGE=124,PLUS_LARGE=125,BACK=126,MAX=10000;
    private static final double NORMAL=rate(false),DEEP=rate(true);
    private HarvestEstimate(){}
    private static double rate(boolean deep){
        int count=0;for(int i=0;i<1000;i++)if(CleaningRules.choose(deep,i)==CleaningRules.Result.BIOMATERIAL)count++;
        return count/1000.0;
    }
    public static double probability(boolean deep){return deep?DEEP:NORMAL;}
    public static int quantity(int n){return Math.max(1,Math.min(MAX,n));}
    public static int adjust(int n,int delta){return (int)Math.max(1,Math.min(MAX,(long)quantity(n)+delta));}
    public static double expected(boolean deep,int n){return probability(deep)*quantity(n);}
    public static double atLeastOne(boolean deep,int n){return -Math.expm1(quantity(n)*Math.log1p(-probability(deep)));}
    public static int forConfidence(boolean deep,double confidence){
        if(!Double.isFinite(confidence)||confidence<=0||confidence>=1)throw new IllegalArgumentException("0 < confidence < 1");
        return (int)Math.ceil(Math.log1p(-confidence)/Math.log1p(-probability(deep)));
    }
    public static long energy(int n){return (long)quantity(n)*CleaningRules.TICKS*CleaningRules.COST;}
    public static long seconds(int n){return (long)quantity(n)*CleaningRules.TICKS/20;}
}
