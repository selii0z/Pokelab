package io.github.selii0z.pokelab.research;
import java.util.*;
/** Bounded sample of actual scan locations, not a natural spawning table. */
public final class HabitatLog {
    public static final int LIMIT=5;
    private final Set<String> biomes=new LinkedHashSet<>();
    public boolean record(String id){
        if(id==null||id.isBlank()||id.length()>256||biomes.size()>=LIMIT)return false;
        return biomes.add(id);
    }
    public int size(){return biomes.size();}
    public List<String> entries(){return List.copyOf(biomes);}
}
