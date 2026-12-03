package io.github.selii0z.pokelab.research;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
public final class ResearchData extends SavedData {
    private static final Factory<ResearchData> FACTORY=new Factory<>(ResearchData::new, ResearchData::load);
    private final Map<UUID,ResearchProfile> profiles=new HashMap<>();
    private final Map<UUID,Set<String>> discoveries=new HashMap<>();
    private final Map<UUID,Map<String,Observation>> journal=new HashMap<>();
    public List<String> observedSpecies(UUID id){return discoveries.getOrDefault(id,Set.of()).stream().sorted().toList();}
    public Observation observation(UUID id,String species){return journal.getOrDefault(id,Map.of()).getOrDefault(species,Observation.unknown());}
    public boolean observe(UUID id,String species,int level,long tick){
        boolean first=observe(id,species);
        var entries=journal.computeIfAbsent(id,k->new HashMap<>());
        entries.put(species,entries.getOrDefault(species,Observation.unknown()).record(level,tick));
        setDirty();return first;
    }
    public int observedCount(UUID id){return discoveries.getOrDefault(id,Set.of()).size();}
    public boolean observe(UUID id,String species){
        if(!discoveries.computeIfAbsent(id,k->new HashSet<>()).add(species)) return false;
        award(id,25); return true;
    }
    public static ResearchData get(MinecraftServer server){
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY,"pokelab_research");
    }
    public ResearchProfile read(UUID id){return profiles.getOrDefault(id,new ResearchProfile());}
    public void award(UUID id,long amount){profiles.computeIfAbsent(id,k->new ResearchProfile()).award(amount);setDirty();}
    public ResearchProfile.Result unlock(UUID id,Technology tech){
        ResearchProfile.Result result=profiles.computeIfAbsent(id,k->new ResearchProfile()).unlock(tech);
        if(result==ResearchProfile.Result.UNLOCKED)setDirty();return result;
    }
    public static ResearchData load(CompoundTag root,HolderLookup.Provider lookup){
        ResearchData data=new ResearchData();CompoundTag players=root.getCompound("players");
        for(String key:players.getAllKeys()){
            UUID id;try{id=UUID.fromString(key);}catch(IllegalArgumentException ex){continue;}
            CompoundTag entry=players.getCompound(key);EnumSet<Technology> known=EnumSet.noneOf(Technology.class);
            CompoundTag flags=entry.getCompound("unlocked");
            for(Technology t:Technology.values())if(flags.getBoolean(t.name()))known.add(t);
            data.profiles.put(id,new ResearchProfile(entry.getLong("xp"),entry.getLong("points"),known));
            var observed=entry.getList("observed",net.minecraft.nbt.Tag.TAG_STRING);
            Set<String> species=new HashSet<>();
            for(int i=0;i<observed.size();i++) species.add(observed.getString(i));
            data.discoveries.put(id,species);
            var history=entry.getCompound("journal");Map<String,Observation> records=new HashMap<>();
            for(String s:history.getAllKeys())if(species.contains(s)){
                var t=history.getCompound(s);var o=Observation.restore(t.getInt("count"),t.getInt("min"),t.getInt("max"),t.getLong("first"),t.getLong("last"));
                if(o.count()>0)records.put(s,o);
            }
            data.journal.put(id,records);
        }return data;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider lookup){
        CompoundTag players=new CompoundTag();
        profiles.forEach((id,profile)->{
            CompoundTag entry=new CompoundTag();entry.putLong("xp",profile.xp());entry.putLong("points",profile.points());
            CompoundTag flags=new CompoundTag();profile.unlocked().forEach(t->flags.putBoolean(t.name(),true));
            entry.put("unlocked",flags);
            var observed=new net.minecraft.nbt.ListTag();
            discoveries.getOrDefault(id,Set.of()).stream().sorted().forEach(s->observed.add(net.minecraft.nbt.StringTag.valueOf(s)));
            entry.put("observed",observed);
            CompoundTag history=new CompoundTag();
            journal.getOrDefault(id,Map.of()).forEach((species,o)->{
                if(o.count()==0)return;
                CompoundTag t=new CompoundTag();t.putInt("count",o.count());t.putInt("min",o.minimum());t.putInt("max",o.maximum());t.putLong("first",o.first());t.putLong("last",o.last());history.put(species,t);
            });
            entry.put("journal",history);players.put(id.toString(),entry);
        });root.putInt("schema",2);root.put("players",players);return root;
    }
}
