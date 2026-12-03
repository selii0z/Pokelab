package io.github.selii0z.pokelab.paleontology;
import com.cobblemon.mod.common.api.fossil.Fossils;
import java.util.*;
/** Server registry view; retired discoveries are retained and cannot be awarded again. */
public final class FossilCatalog {
    private FossilCatalog(){}
    public record Entry(String id,String species,int ingredients,boolean known,boolean available){}
    public record View(List<Entry> rows,int active,int identified,boolean registryAvailable){}
    public static View read(Set<String> known){
        TreeMap<String,Entry> entries=new TreeMap<>();
        boolean available=true;
        try{
            for(var fossil:Fossils.all()){
                if(fossil==null||fossil.getIdentifier()==null)continue;
                String id=fossil.getIdentifier().toString();
                if(!FossilRules.validId(id))continue;
                var result=fossil.getResult();
                String species=result==null||result.getSpecies()==null?"":result.getSpecies();
                entries.put(id,new Entry(id,species,fossil.getFossils().size(),known.contains(id),true));
            }
        }catch(RuntimeException|LinkageError ex){entries.clear();available=false;}
        int active=entries.size(),identified=(int)entries.values().stream().filter(Entry::known).count();
        for(String id:known)entries.putIfAbsent(id,new Entry(id,"",0,true,false));
        return new View(List.copyOf(entries.values()),active,identified,available);
    }
}
