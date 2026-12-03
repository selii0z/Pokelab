package io.github.selii0z.pokelab.research;
public final class JournalRules {
    public static final int ROWS=6,TEXT=64,HEADER=14,STRIDE=TEXT+5,VARIANT=HEADER+ROWS*STRIDE,STUDY=VARIANT+TEXT+3,FOSSIL=STUDY+5,FOSSIL_TEXT=FOSSIL+7,FIELDS=FOSSIL_TEXT+ROWS*TEXT;
    private JournalRules(){}
    public static int pages(int count){return count<=0?1:1+(count-1)/ROWS;}
    public static int page(int requested,int count){return Math.max(0,Math.min(pages(count)-1,requested));}
    public static int low(int value){return value&65535;}
    public static int high(int value){return (value>>>16)&65535;}
    public static int join(int low,int high){return (low&65535)|((high&65535)<<16);}
    public static String bounded(String value){return value.length()<=TEXT?value:value.substring(0,TEXT-1)+"…";}
    public static final int SELECT_BASE=20, UNLOCK_BASE=64;
    public static Technology technology(int ordinal){return ordinal>=0&&ordinal<Technology.values().length?Technology.values()[ordinal]:null;}
    public static boolean known(int mask,Technology t){return (mask&(1<<t.ordinal()))!=0;}
    public static ResearchProfile.Result eligibility(int mask,long xp,long points,Technology t){
        if(known(mask,t))return ResearchProfile.Result.ALREADY_UNLOCKED;
        for(var requirement:t.prerequisites)if(!known(mask,requirement))return ResearchProfile.Result.MISSING_PREREQUISITES;
        if(xp<t.minXp)return ResearchProfile.Result.INSUFFICIENT_XP;
        if(points<t.cost)return ResearchProfile.Result.INSUFFICIENT_POINTS;
        return ResearchProfile.Result.UNLOCKED;
    }
    public static int technologyMask(ResearchProfile p){int mask=0;for(var t:p.unlocked())mask|=1<<t.ordinal();return mask;}
}
