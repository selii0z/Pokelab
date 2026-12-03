package io.github.selii0z.pokelab.incubation;
public final class IncubationMath {
    public static final int STEP=10, NORMAL_SPEED=2, BOOST_SPEED=4, BOOST_DURATION=1200;
    private IncubationMath(){}
    public static int remaining(int timer,int amount){return Math.max(0,Math.max(0,timer)-Math.max(0,amount));}
    public static int restoreBoost(int ticks){return Math.max(0,Math.min(BOOST_DURATION,ticks));}
    public static int step(boolean boost){return STEP*(boost?BOOST_SPEED:NORMAL_SPEED);}
    public static int useBoost(int ticks){return Math.max(0,restoreBoost(ticks)-STEP);}
}
