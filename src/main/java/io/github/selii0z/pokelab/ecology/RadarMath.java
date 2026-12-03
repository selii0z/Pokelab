package io.github.selii0z.pokelab.ecology;
import java.util.List;
/** Quantized snapshots sent to the client, never the exact outbreak center. */
public final class RadarMath {
    public static final int RANGE=512, GRID=32, CAPACITY=20000, COST=100, PERIOD=20;
    private static final List<String> SPECIES=List.of("","hoothoot","sentret","wooper","mareep","bunnelby","spinarak","caterpie","weedle","wurmple","swinub");
    private RadarMath(){}
    public static int speciesCode(String id){return Math.max(0,SPECIES.indexOf(id));}
    public static String species(int code){return code>=1&&code<SPECIES.size()?SPECIES.get(code):"";}
    public static boolean within(long dx,long dz){return Math.abs((double)dx)<=RANGE&&Math.abs((double)dz)<=RANGE&&(double)dx*dx+(double)dz*dz<=(double)RANGE*RANGE;}
    public static int quantize(long offset){return (int)Math.max(-RANGE,Math.min(RANGE,Math.round(offset/(double)GRID)*GRID));}
    public static int seconds(long ticks){return (int)Math.min(32767,Math.ceil(Math.max(0L,ticks)/20.0));}
    public static int band(long dx,long dz){return (int)Math.min(RANGE,Math.floor(Math.hypot(dx,dz)/128)*128);}
}
