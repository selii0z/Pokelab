package io.github.selii0z.pokelab.ecology;
/** Eight compass sectors; server sends a sector, never exact outbreak coordinates. */
public final class RadarGuidance{
    private RadarGuidance(){}
    public static int direction(long x,long z){
        if(x==0&&z==0)return 8;
        return Math.floorMod((int)Math.floor(Math.atan2((double)x,-(double)z)*4/Math.PI+.5),8);
    }
    public static int zoom(int range,int band){
        int target=256;
        while(target<range&&target<2L*(band+128))target*=2;
        return Math.min(range,target);
    }
}
