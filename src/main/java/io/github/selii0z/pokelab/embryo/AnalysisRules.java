package io.github.selii0z.pokelab.embryo;
public final class AnalysisRules {
    public static final int SLOTS=18,CAPACITY=20000,COST=20,TICKS=100;
    public static final int TEXT_LENGTH=48,FIELDS=12,BASE=13,DATA_SIZE=BASE+FIELDS*TEXT_LENGTH;
    public static final int WIRE_SIZE=DATA_SIZE+2;
    private AnalysisRules(){}
    public static int remaining(int progress){return TICKS-Math.clamp(progress,0,TICKS);}
    public static int advance(int progress,boolean unchanged,boolean powered){
        if(!unchanged)return 0;
        return Math.min(TICKS,Math.max(0,progress)+(powered?1:0));
    }
    public static int validIv(Integer value){return value!=null&&value>=0&&value<=31?value:-1;}
    public static int total(int[] values){if(values.length!=6)return -1;int sum=0;for(int v:values){if(validIv(v)<0)return -1;sum+=v;}return sum;}
    public static int perfect(int[] values){if(total(values)<0)return -1;int n=0;for(int value:values)if(value==31)n++;return n;}
    public static final int ALL_SLOTS=(1<<SLOTS)-1;
    public static int safeMask(int mask){return mask&ALL_SLOTS;}
    public static int restoreProgress(int progress){return Math.max(0,Math.min(TICKS-1,progress));}
    public static int scanPhase(int progress){int p=Math.floorMod(progress/5,6);return p<=3?p:6-p;}
    /** 0 unknown or contradictory; 1 ordinary; 2 hidden. */
    public static int abilityKind(boolean ordinary,boolean hidden){return ordinary==hidden?0:hidden?2:1;}
    public static boolean validSlot(int i){return i>=0&&i<SLOTS;}
    public static String text(String value){if(value==null)return "";String s=value.replaceAll("[\\p{Cntrl}]","");return s.substring(0,Math.min(TEXT_LENGTH,s.length()));}
}
