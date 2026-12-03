package io.github.selii0z.pokelab.energy;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
/** Personal labels are not group identifiers or access grants. */
public final class GroupNamesData extends SavedData {
    private static final Factory<GroupNamesData> FACTORY=new Factory<>(GroupNamesData::new,GroupNamesData::load);
    private final Map<UUID,String[]> names=new HashMap<>();
    public static GroupNamesData get(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(FACTORY,"pokelab_group_names");}
    public String name(UUID id,int group){
        var values=names.get(id);return values==null||group<1||group>ProductionGroups.GROUPS?"":values[group-1];
    }
    public boolean set(UUID id,int group,String raw){
        String value=LabNames.validate(raw);if(group<1||group>ProductionGroups.GROUPS||value==null)return false;
        String[] values=names.computeIfAbsent(id,k->{String[] a=new String[ProductionGroups.GROUPS];Arrays.fill(a,"");return a;});
        values[group-1]=value;if(Arrays.stream(values).allMatch(String::isEmpty))names.remove(id);setDirty();return true;
    }
    private static GroupNamesData load(CompoundTag root,HolderLookup.Provider lookup){
        var data=new GroupNamesData();var players=root.getCompound("players");
        for(String key:players.getAllKeys())try{
            UUID id=UUID.fromString(key);var t=players.getCompound(key);String[] a=new String[ProductionGroups.GROUPS];
            for(int i=0;i<a.length;i++)a[i]=LabNames.restore(t.getString(Integer.toString(i+1)));
            if(Arrays.stream(a).anyMatch(s->!s.isEmpty()))data.names.put(id,a);
        }catch(IllegalArgumentException ignored){}
        return data;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider lookup){
        var players=new CompoundTag();names.forEach((id,a)->{var t=new CompoundTag();for(int i=0;i<a.length;i++)if(!a[i].isEmpty())t.putString(Integer.toString(i+1),a[i]);players.put(id.toString(),t);});
        root.put("players",players);root.putInt("schema",1);return root;
    }
}
