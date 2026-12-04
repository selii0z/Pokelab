package io.github.selii0z.pokelab.ecology;
import java.util.List;
/** First curated terrestrial outbreak pool. Not a replacement for Cobblemon's spawn tables. */
public final class SwarmRules {
    public static final int DURATION=12000, INTERVAL=24000, RETRY=1200, WAVE_INTERVAL=600, BUDGET=24, WAVE_SIZE=4, RADIUS=16;
    public static final int MAX_ACTIVE=4, MIN_SEPARATION=192, START_INTERVAL=3600, MAX_ID=32767;
    public enum Kind {
        COMMON(0,12000,24), STORM(1,9600,18), LUNAR(2,9600,18), POLAR(3,12000,18), EXCEPTIONAL(4,7200,8);
        public final int code,duration,budget;
        Kind(int code,int duration,int budget){this.code=code;this.duration=duration;this.budget=budget;}
        public static Kind fromCode(int code){for(Kind k:values())if(k.code==code)return k;return COMMON;}
    }
    public record Pool(Kind kind,List<String> species){}
    private SwarmRules(){}
    public static boolean fullMoon(long dayTime){return Math.floorMod(Math.floorDiv(dayTime,24000L),8L)==0;}
    private static boolean plains(String biome){return List.of("minecraft:plains","minecraft:sunflower_plains","minecraft:meadow").contains(biome);}
    private static boolean woods(String biome){return List.of("minecraft:forest","minecraft:birch_forest","minecraft:flower_forest").contains(biome);}
    private static boolean cold(String biome){return List.of("minecraft:snowy_plains","minecraft:snowy_taiga","minecraft:grove","minecraft:ice_spikes").contains(biome);}
    public static Pool choose(String biome,boolean raining,boolean thunder,boolean night,boolean fullMoon,int roll){
        // One roll per start attempt, after suitable terrain is found. No independent rolls per species.
        if(roll<0||roll>=1000)throw new IllegalArgumentException("roll must be 0..999");
        if(roll<5){
            if(plains(biome))return new Pool(Kind.EXCEPTIONAL,List.of("riolu","ralts"));
            if(woods(biome))return new Pool(Kind.EXCEPTIONAL,List.of("absol","ralts"));
            if(cold(biome))return new Pool(Kind.EXCEPTIONAL,List.of("absol"));
        }
        if(roll<205&&thunder&&(plains(biome)||woods(biome)))return new Pool(Kind.STORM,List.of("shinx","electrike","mareep"));
        if(roll<155&&night&&fullMoon&&(plains(biome)||woods(biome)))return new Pool(Kind.LUNAR,List.of("clefairy","munna","hoothoot"));
        if(roll<305&&cold(biome)&&raining)return new Pool(Kind.POLAR,List.of("snorunt","snover","swinub"));
        return new Pool(Kind.COMMON,species(biome,raining,night));
    }
    public static final int OBSERVATION_RADIUS=48, INITIAL_RETRY=100;
    public static int initialSize(Kind kind){return switch(kind){case COMMON->10;case EXCEPTIONAL->4;default->8;};}
    public static int activeCap(Kind kind){return switch(kind){case COMMON->12;case EXCEPTIONAL->4;default->10;};}
    public static int waveLimit(Kind kind,int spawned,int present){
        if(present<0)return 0;
        int used=Math.max(0,spawned);
        int request=used<initialSize(kind)?initialSize(kind)-used:kind==Kind.EXCEPTIONAL?2:WAVE_SIZE;
        return Math.max(0,Math.min(request,Math.min(kind.budget-used,activeCap(kind)-present)));
    }
    public static int waveLimit(Kind kind,int spawned){return waveLimit(kind,spawned,0);}
    public static int waveDelay(Kind kind,int spawned){return spawned<initialSize(kind)?INITIAL_RETRY:WAVE_INTERVAL;}
    public static String eventTag(int id,long end){return "pokelab_swarm_"+id+"_"+end;}
    public static int nextId(int id){return id>=1&&id<MAX_ID?id+1:1;}
    public static boolean separated(int x,int z,int cx,int cz){return !within(x,z,cx,cz,MIN_SEPARATION-1);}
    public static List<String> species(String biome,boolean raining,boolean night){
        return switch(biome){
            case "minecraft:plains","minecraft:sunflower_plains","minecraft:meadow" -> night?List.of("hoothoot","sentret"):raining?List.of("wooper","mareep"):List.of("mareep","sentret","bunnelby");
            case "minecraft:forest","minecraft:birch_forest","minecraft:flower_forest" -> night?List.of("hoothoot","spinarak"):List.of("caterpie","weedle","wurmple");
            case "minecraft:taiga","minecraft:old_growth_pine_taiga","minecraft:old_growth_spruce_taiga" -> List.of("swinub","sentret");
            case "minecraft:snowy_plains","minecraft:snowy_taiga","minecraft:grove","minecraft:ice_spikes" -> List.of("swinub","snorunt");
            default -> List.of();
        };
    }
    public static boolean validSpecies(String s){return List.of("hoothoot","sentret","wooper","mareep","bunnelby","spinarak","caterpie","weedle","wurmple","swinub","riolu","ralts","absol","shinx","electrike","clefairy","munna","snorunt","snover").contains(s);}
    public static int waveLimit(int spawned){return waveLimit(Kind.COMMON,spawned);}
    public static boolean expired(long now,long end){return now>=end;}
    public static boolean within(int x,int z,int cx,int cz,int radius){
        double dx=(double)x-cx,dz=(double)z-cz;return radius>=0&&dx*dx+dz*dz<=(double)radius*radius;
    }
    public static int distanceBand(int x,int z,int cx,int cz){return (int)Math.min(Integer.MAX_VALUE,Math.floor(Math.hypot((double)x-cx,(double)z-cz)/128)*128);}
}
