package io.github.selii0z.pokelab.research;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
public final class ResearchData extends SavedData {
    private static final Factory<ResearchData> FACTORY=new Factory<>(ResearchData::new, ResearchData::load);
    private final Map<UUID,ResearchProfile> profiles=new HashMap<>();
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
        }return data;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider lookup){
        CompoundTag players=new CompoundTag();
        profiles.forEach((id,profile)->{
            CompoundTag entry=new CompoundTag();entry.putLong("xp",profile.xp());entry.putLong("points",profile.points());
            CompoundTag flags=new CompoundTag();profile.unlocked().forEach(t->flags.putBoolean(t.name(),true));
            entry.put("unlocked",flags);players.put(id.toString(),entry);
        });root.putInt("schema",1);root.put("players",players);return root;
    }
}
