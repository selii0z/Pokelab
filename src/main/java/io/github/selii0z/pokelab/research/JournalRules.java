package io.github.selii0z.pokelab.research;
public final class JournalRules {
    public static final int ROWS=6,TEXT=64,HEADER=12,STRIDE=TEXT+5,FIELDS=HEADER+ROWS*STRIDE;
    private JournalRules(){}
    public static int pages(int count){return count<=0?1:1+(count-1)/ROWS;}
    public static int page(int requested,int count){return Math.max(0,Math.min(pages(count)-1,requested));}
    public static int low(int value){return value&65535;}
    public static int high(int value){return (value>>>16)&65535;}
    public static int join(int low,int high){return (low&65535)|((high&65535)<<16);}
    public static String bounded(String value){return value.length()<=TEXT?value:value.substring(0,TEXT-1)+"…";}
    public static int technologyMask(ResearchProfile p){int mask=0;for(var t:p.unlocked())mask|=1<<t.ordinal();return mask;}
}
