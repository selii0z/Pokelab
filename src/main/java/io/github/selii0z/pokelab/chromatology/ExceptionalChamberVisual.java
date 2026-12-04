package io.github.selii0z.pokelab.chromatology;

/** Presentation only: does not grant production permissions or consume FE. */
public final class ExceptionalChamberVisual {
    public static final int OFF=0,STANDBY=1,WORKING=2,PAUSED=3,READY=4;
    private ExceptionalChamberVisual(){}
    public static int mode(boolean intact,boolean locked,boolean running,boolean outputPresent,int energy){
        if(!intact)return OFF;
        if(locked)return running?WORKING:PAUSED;
        if(outputPresent)return READY;
        return energy>0?STANDBY:OFF;
    }
    public static boolean moving(int mode){return mode==STANDBY||mode==WORKING;}
    public static int light(int mode){return switch(mode){case STANDBY->6;case WORKING->12;case PAUSED->4;case READY->10;default->0;};}
    public static int particles(long tick,long position,int mode){
        int period=mode==WORKING?2:mode==STANDBY?4:mode==READY?10:0;
        if(period==0||Math.floorMod(Math.floorMod(tick,period)+Math.floorMod(position,period),period)!=0)return 0;
        return mode==WORKING?4:mode==STANDBY?3:2;
    }
}
