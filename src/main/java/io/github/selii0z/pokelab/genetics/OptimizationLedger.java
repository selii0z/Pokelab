package io.github.selii0z.pokelab.genetics;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Server-wide UUID budget survives player changes. Audit records are bounded by the lifetime budget. */
public final class OptimizationLedger extends SavedData {
    private static final Factory<OptimizationLedger> FACTORY=new Factory<>(OptimizationLedger::new,OptimizationLedger::load);
    private final Map<UUID,Integer> used=new HashMap<>();
    private final Map<UUID,Map<Integer,EditRecord>> history=new HashMap<>();
    private boolean sealed;
    public static OptimizationLedger get(MinecraftServer server){return server.overworld().getDataStorage().computeIfAbsent(FACTORY,"pokelab_genetic_ledger");}
    public int count(UUID id){return used.getOrDefault(id,0);}
    public boolean capacity(UUID id){return !sealed&&(used.containsKey(id)||used.size()<OptimizationRules.MAX_RECORDS);}
    public EditRecord record(UUID id,int index){return history.getOrDefault(id,Map.of()).get(index);}
    public EditRecord reserve(UUID id,int prior,int stat,int before,UUID player,long tick){
        if(id==null||player==null||tick<0||!capacity(id))return null;
        int n=OptimizationRules.used(count(id),prior);
        if(!OptimizationRules.canApply(stat,before,n))return null;
        EditRecord entry=new EditRecord(n+1,stat,before,player,tick,EditRecord.RESERVED);
        used.put(id,n+1);history.computeIfAbsent(id,k->new HashMap<>()).put(n+1,entry);setDirty();return entry;
    }
    public void finish(UUID id,EditRecord reservation,boolean success){
        if(!reservation.equals(record(id,reservation.index()))||reservation.status()!=EditRecord.RESERVED)return;
        history.get(id).put(reservation.index(),reservation.finish(success));setDirty();
    }
    private static OptimizationLedger load(CompoundTag root,HolderLookup.Provider lookup){
        var ledger=new OptimizationLedger();ledger.sealed=root.getBoolean("sealed");
        var records=root.getCompound("records");
        if(records.getAllKeys().size()>OptimizationRules.MAX_RECORDS){ledger.sealed=true;return ledger;}
        for(String key:records.getAllKeys())try{
            UUID id=UUID.fromString(key);int count=records.getInt(key);
            if(!records.contains(key,Tag.TAG_INT)||count<0||count>OptimizationRules.LIMIT){ledger.sealed=true;continue;}
            ledger.used.merge(id,count,Math::max);
        }catch(IllegalArgumentException ex){ledger.sealed=true;}
        var all=root.getCompound("history");
        for(String key:all.getAllKeys())try{
            UUID id=UUID.fromString(key);if(!ledger.used.containsKey(id)){ledger.sealed=true;continue;}
            var rows=all.getCompound(key);
            for(int i=1;i<=ledger.count(id);i++){
                if(!rows.contains(Integer.toString(i)))continue;
                var row=rows.getCompound(Integer.toString(i));
                try{
                    int status=row.getInt("status");
                    if(status==EditRecord.RESERVED)status=EditRecord.UNCERTAIN;
                    EditRecord e=new EditRecord(i,row.getInt("stat"),row.getInt("before"),row.getUUID("player"),row.getLong("tick"),status);
                    ledger.history.computeIfAbsent(id,k->new HashMap<>()).put(i,e);
                }catch(RuntimeException malformed){/* retain the budget even when audit detail is unreadable */}
            }
        }catch(IllegalArgumentException ex){ledger.sealed=true;}
        return ledger;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider lookup){
        root.putInt("schema",2);root.putBoolean("sealed",sealed);
        var records=new CompoundTag();used.forEach((id,n)->records.putInt(id.toString(),n));root.put("records",records);
        var all=new CompoundTag();
        history.forEach((id,entries)->{
            var rows=new CompoundTag();entries.forEach((index,e)->{
                var row=new CompoundTag();row.putInt("stat",e.stat());row.putInt("before",e.before());row.putUUID("player",e.player());row.putLong("tick",e.tick());row.putInt("status",e.status());rows.put(Integer.toString(index),row);
            });all.put(id.toString(),rows);
        });root.put("history",all);return root;
    }
}
