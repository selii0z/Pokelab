package io.github.selii0z.pokelab.embryo;
public final class AnalysisRules {
    public static final int SLOTS=18,CAPACITY=20000,COST=20,TICKS=100;
    public static final int TEXT_LENGTH=48,FIELDS=11,BASE=13,DATA_SIZE=BASE+FIELDS*TEXT_LENGTH;
    private AnalysisRules(){}
    public static int advance(int progress,boolean unchanged,boolean powered){
        if(!unchanged)return 0;
        return Math.min(TICKS,Math.max(0,progress)+(powered?1:0));
    }
    public static int validIv(Integer value){return value!=null&&value>=0&&value<=31?value:-1;}
    public static int total(int[] values){if(values.length!=6)return -1;int sum=0;for(int v:values){if(validIv(v)<0)return -1;sum+=v;}return sum;}
    public static int perfect(int[] values){if(total(values)<0)return -1;int n=0;for(int value:values)if(value==31)n++;return n;}
    public static boolean validSlot(int i){return i>=0&&i<SLOTS;}
    public static String text(String value){if(value==null)return "";String s=value.replaceAll("[\\p{Cntrl}]","");return s.substring(0,Math.min(TEXT_LENGTH,s.length()));}
}
