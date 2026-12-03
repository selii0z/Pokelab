package io.github.selii0z.pokelab.automation;
public final class AutomationRules {
    private AutomationRules(){}
    public static boolean input(boolean automatic,boolean running,boolean bottom,int slot,int output){
        return automatic&&!running&&!bottom&&slot>=0&&slot<output;
    }
    public static boolean output(boolean automatic,boolean bottom,int slot,int output){
        return automatic&&bottom&&slot==output;
    }
    public static int accepted(int current,int limit,int offered,boolean compatible){
        if(!compatible||current<0||limit<=0||offered<=0)return 0;
        return Math.min(offered,Math.max(0,limit-current));
    }
    public static boolean shouldStart(boolean automatic,boolean running,long tick){return automatic&&!running&&Math.floorMod(tick,20)==0;}
}
