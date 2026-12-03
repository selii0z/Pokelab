package io.github.selii0z.pokelab.ecology;
import java.util.List;
/** First curated terrestrial outbreak pool. Not a replacement for Cobblemon's spawn tables. */
public final class SwarmRules {
    public static final int DURATION=12000, INTERVAL=24000, RETRY=1200, WAVE_INTERVAL=400, BUDGET=24, WAVE_SIZE=3, RADIUS=32;
    public static final int MAX_ACTIVE=4, MIN_SEPARATION=192, START_INTERVAL=3600, MAX_ID=32767;
    private SwarmRules(){}
    public static int nextId(int id){return id>=1&&id<MAX_ID?id+1:1;}
    public static boolean separated(int x,int z,int cx,int cz){return !within(x,z,cx,cz,MIN_SEPARATION-1);}
    public static List<String> species(String biome,boolean raining,boolean night){
        return switch(biome){
            case "minecraft:plains","minecraft:sunflower_plains","minecraft:meadow" -> night?List.of("hoothoot","sentret"):raining?List.of("wooper","mareep"):List.of("mareep","sentret","bunnelby");
            case "minecraft:forest","minecraft:birch_forest","minecraft:flower_forest" -> night?List.of("hoothoot","spinarak"):List.of("caterpie","weedle","wurmple");
            case "minecraft:taiga","minecraft:old_growth_pine_taiga","minecraft:old_growth_spruce_taiga" -> List.of("swinub","sentret");
            default -> List.of();
        };
    }
    public static boolean validSpecies(String s){return List.of("hoothoot","sentret","wooper","mareep","bunnelby","spinarak","caterpie","weedle","wurmple","swinub").contains(s);}
    public static int waveLimit(int spawned){return Math.max(0,Math.min(WAVE_SIZE,BUDGET-Math.max(0,spawned)));}
    public static boolean expired(long now,long end){return now>=end;}
    public static boolean within(int x,int z,int cx,int cz,int radius){
        double dx=(double)x-cx,dz=(double)z-cz;return radius>=0&&dx*dx+dz*dz<=(double)radius*radius;
    }
    public static int distanceBand(int x,int z,int cx,int cz){return (int)Math.min(Integer.MAX_VALUE,Math.floor(Math.hypot((double)x-cx,(double)z-cz)/128)*128);}
}
