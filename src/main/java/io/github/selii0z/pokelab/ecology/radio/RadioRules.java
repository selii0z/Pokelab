package io.github.selii0z.pokelab.ecology.radio;
/** Bounded, same-dimension radio links. Distances are horizontal in blocks. */
public final class RadioRules {
    public static final int LINK_RANGE=2048,ANTENNA_RANGE=1024,MAX_RANGE=16384,MAX_LINKS=4,MAX_NODES=16;
    public static final int CAPACITY=20000,ANTENNA_COST=100,RELAY_COST=40,PERIOD=20;
    private RadioRules(){}
    public static boolean within(long dx,long dz,int radius){return radius>=0&&Math.abs((double)dx)<=radius&&Math.abs((double)dz)<=radius&&(double)dx*dx+(double)dz*dz<=(double)radius*radius;}
    public static int quantize(long offset){long n=Math.max(-MAX_RANGE,Math.min((long)MAX_RANGE,offset));return (int)(Math.round(n/32.0)*32);}
    public static int band(long dx,long dz){return (int)Math.min(MAX_RANGE-128,Math.floor(Math.hypot(dx,dz)/128)*128);}
    public static int scale(int localRange, int maxOffset){return Math.min(MAX_RANGE,Math.max(localRange,Math.max(0,maxOffset)));}
    public static boolean online(long now,long paidUntil){return now>=0&&now<paidUntil;}
}
