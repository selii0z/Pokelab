package io.github.selii0z.pokelab.research;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
/** Personal settings, shared between a player's tablet and research terminals. */
public final class OsPreferencesData extends SavedData {
    private static final Factory<OsPreferencesData> FACTORY=new Factory<>(OsPreferencesData::new,OsPreferencesData::load);
    private final Map<UUID,OsPreferences> players=new HashMap<>();
    public static OsPreferencesData get(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(FACTORY,"pokelab_os_preferences");}
    public OsPreferences read(UUID id){return players.getOrDefault(id,OsPreferences.DEFAULT);}
    public void set(UUID id,OsPreferences value){
        if(value.equals(read(id)))return;
        if(value.equals(OsPreferences.DEFAULT))players.remove(id);else players.put(id,value);setDirty();
    }
    private static OsPreferencesData load(CompoundTag root,HolderLookup.Provider lookup){
        var result=new OsPreferencesData();var tag=root.getCompound("players");
        for(String key:tag.getAllKeys())try{
            UUID id=UUID.fromString(key);var t=tag.getCompound(key);var prefs=new OsPreferences(t.getInt("theme"),t.getInt("favorites"));
            if(!prefs.equals(OsPreferences.DEFAULT))result.players.put(id,prefs);
        }catch(IllegalArgumentException ignored){}
        return result;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider lookup){
        var tag=new CompoundTag();players.forEach((id,p)->{var t=new CompoundTag();t.putInt("theme",p.theme());t.putInt("favorites",p.favorites());tag.put(id.toString(),t);});
        root.put("players",tag);root.putInt("schema",1);return root;
    }
}
