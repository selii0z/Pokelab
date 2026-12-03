package io.github.selii0z.pokelab.ecology;
/** Costs are per 20 game ticks. Precision is independent of distance from the station. */
public enum RadarTier {
    MK1(512,32,128,20000,100,80),
    MK2(2048,32,128,60000,300,160),
    MK3(8192,32,128,120000,800,320);
    public final int range,grid,distanceBand,capacity,cost,receive;
    RadarTier(int range,int grid,int distanceBand,int capacity,int cost,int receive){
        this.range=range;this.grid=grid;this.distanceBand=distanceBand;this.capacity=capacity;this.cost=cost;this.receive=receive;
    }
    public boolean within(long dx,long dz){
        return Math.abs((double)dx)<=range&&Math.abs((double)dz)<=range&&(double)dx*dx+(double)dz*dz<=(double)range*range;
    }
    public int quantize(long offset){long bounded=Math.max(-range,Math.min((long)range,offset));return (int)(Math.round(bounded/(double)grid)*grid);}
    public int band(long dx,long dz){return (int)Math.min(range-distanceBand,Math.floor(Math.hypot(dx,dz)/distanceBand)*distanceBand);}
    public int bandEnd(int start){return Math.min(range,Math.max(0,start)+distanceBand);}
    public static int lowWord(int value){return value&65535;}
    public static int highWord(int value){return (value>>>16)&65535;}
    public static int joinWords(int low,int high){return (low&65535)|((high&65535)<<16);}
}
