package io.github.selii0z.pokelab.incubation;
public final class IncubationMath {
    public static final int STEP=10, NORMAL_SPEED=2, BOOST_SPEED=4, BOOST_DURATION=1200;
    private IncubationMath(){}
    public static int remaining(int timer,int amount){return Math.max(0,Math.max(0,timer)-Math.max(0,amount));}
    /** Wall-clock estimate at 20 TPS with uninterrupted FE and queued catalysts. */
    public static long estimatedTicks(int timer,int speed,int boostedSpeed,int boost,int catalysts){
        if(timer<0||speed<=0||boostedSpeed<=0)return -1;
        if(timer==0)return 0;
        long steps=(restoreBoost(boost)+STEP-1L)/STEP+Math.max(0,Math.min(64,catalysts))*(BOOST_DURATION/(long)STEP);
        long fast=(long)STEP*boostedSpeed,normal=(long)STEP*speed;
        long used=Math.min(steps,(timer+fast-1)/fast);
        long left=Math.max(0,timer-used*fast);
        return (used+(left+normal-1)/normal)*STEP;
    }
    public static String clock(long ticks){
        if(ticks<0)return "--:--:--";
        long s=ticks/20+(ticks%20==0?0:1);
        return String.format(java.util.Locale.ROOT,"%02d:%02d:%02d",s/3600,(s/60)%60,s%60);
    }
    public static int restoreBoost(int ticks){return Math.max(0,Math.min(BOOST_DURATION,ticks));}
    public static int step(boolean boost){return STEP*(boost?BOOST_SPEED:NORMAL_SPEED);}
    public static int useBoost(int ticks){return Math.max(0,restoreBoost(ticks)-STEP);}
}
