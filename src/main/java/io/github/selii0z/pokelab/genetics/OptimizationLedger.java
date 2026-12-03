package io.github.selii0z.pokelab.genetics;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Server-wide UUID budget survives player changes. Count is reserved before attempting the edit. */
public final class OptimizationLedger extends SavedData {
    private static final Factory<OptimizationLedger> FACTORY=new Factory<>(OptimizationLedger::new,OptimizationLedger::load);
    private final Map<UUID,Integer> used=new HashMap<>();
    private boolean sealed;
    public static OptimizationLedger get(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(FACTORY,"pokelab_genetic_ledger");}
    public int count(UUID id){return used.getOrDefault(id,0);}
    public boolean capacity(UUID id){return !sealed&&(used.containsKey(id)||used.size()<OptimizationRules.MAX_RECORDS);}
    public boolean reserve(UUID id,int prior){
        if(!capacity(id))return false;
        int n=OptimizationRules.used(count(id),prior);if(n>=OptimizationRules.LIMIT)return false;
        used.put(id,n+1);setDirty();return true;
    }
    private static OptimizationLedger load(CompoundTag root,HolderLookup.Provider lookup){
        var ledger=new OptimizationLedger();ledger.sealed=root.getBoolean("sealed");
        var records=root.getCompound("records");
        if(records.getAllKeys().size()>OptimizationRules.MAX_RECORDS){ledger.sealed=true;return ledger;}
        for(String key:records.getAllKeys())try{ledger.used.put(UUID.fromString(key),OptimizationRules.clamp(records.getInt(key)));}catch(IllegalArgumentException ex){ledger.sealed=true;}
        return ledger;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider lookup){
        root.putBoolean("sealed",sealed);var records=new CompoundTag();used.forEach((id,n)->records.putInt(id.toString(),n));root.put("records",records);return root;
    }
}
