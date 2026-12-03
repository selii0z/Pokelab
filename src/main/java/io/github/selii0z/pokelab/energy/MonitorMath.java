package io.github.selii0z.pokelab.energy;
public final class MonitorMath {
    public static final int CABLES=128,MACHINES=64,ROWS=6,PERIOD=20;
    private MonitorMath(){}
    public static long add(long total,int amount){return amount<=0?total:total>Long.MAX_VALUE-amount?Long.MAX_VALUE:total+amount;}
    public static int percent(int stored,int capacity){return capacity<=0?0:(int)(100L*Math.max(0,Math.min(stored,capacity))/capacity);}
    public static boolean low(int stored,int capacity){return capacity>0&&10L*stored<capacity;}
    public static int rate10(long delta,long ticks){
        if(delta<0||ticks<=0)return -1;
        double rate=10.0*delta/ticks;return (int)Math.min(Integer.MAX_VALUE,Math.round(rate));
    }
    public static int pages(int count){return count<=0?1:1+(count-1)/ROWS;}
}
