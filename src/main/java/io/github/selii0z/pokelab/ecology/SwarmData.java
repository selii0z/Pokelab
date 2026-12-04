package io.github.selii0z.pokelab.ecology;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;

public final class SwarmData extends SavedData {
    private static final Factory<SwarmData> FACTORY=new Factory<>(SwarmData::new,SwarmData::load);
    public record Active(int id,String species,String biome,BlockPos center,long end,long nextWave,int spawned,SwarmRules.Kind kind){}
    private final Map<Integer,Active> events=new LinkedHashMap<>();
    // Ephemeral local observations: never persist an old live population count.
    private final Map<Integer,Integer> observed=new HashMap<>();
    public int observed(int id){return observed.getOrDefault(id,-1);}
    public void observe(int id,int count){if(events.containsKey(id))observed.put(id,count<0?-1:Math.min(count,SwarmRules.BUDGET));}
    private long nextEvent;
    private int nextId=1;
    private boolean automatic=true;
    public static SwarmData get(ServerLevel level){return level.getDataStorage().computeIfAbsent(FACTORY,"pokelab_swarms");}
    public List<Active> events(){return List.copyOf(events.values());}
    public boolean full(){return events.size()>=SwarmRules.MAX_ACTIVE;}
    public boolean separated(BlockPos pos){for(var s:events.values())if(!SwarmRules.separated(pos.getX(),pos.getZ(),s.center.getX(),s.center.getZ()))return false;return true;}
    public long nextEvent(){return nextEvent;}
    public boolean automatic(){return automatic;}
    public void automatic(boolean value){automatic=value;setDirty();}
    public void schedule(long tick){nextEvent=tick;setDirty();}
    public boolean start(String species,String biome,BlockPos center,long now,SwarmRules.Kind kind){
        if(full()||!separated(center)||!SwarmRules.validSpecies(species))return false;
        while(events.containsKey(nextId))nextId=SwarmRules.nextId(nextId);
        int id=nextId;nextId=SwarmRules.nextId(nextId);
        events.put(id,new Active(id,species,biome,center.immutable(),now+kind.duration,now,0,kind));
        nextEvent=now+SwarmRules.START_INTERVAL;setDirty();return true;
    }
    public void wave(int id,long now,int spawned){
        Active s=events.get(id);
        if(s!=null){events.put(id,new Active(id,s.species,s.biome,s.center,s.end,now+SwarmRules.waveDelay(s.kind,Math.min(s.kind.budget,s.spawned+Math.max(0,spawned))),Math.min(s.kind.budget,s.spawned+Math.max(0,spawned)),s.kind));setDirty();}
    }
    public void expire(int id){observed.remove(id);if(events.remove(id)!=null)setDirty();}
    public boolean stop(int id){observed.remove(id);if(events.remove(id)==null)return false;setDirty();return true;}
    public void stop(long now){events.clear();observed.clear();nextEvent=now+SwarmRules.INTERVAL;setDirty();}
    private void readEvent(CompoundTag t,int id){
        if(full()||id<1||id>SwarmRules.MAX_ID||events.containsKey(id))return;
        String species=t.getString("species");SwarmRules.Kind kind=SwarmRules.Kind.fromCode(t.getInt("kind"));
        if(SwarmRules.validSpecies(species)&&t.getLong("end")>0)
            events.put(id,new Active(id,species,t.getString("biome"),BlockPos.of(t.getLong("center")),t.getLong("end"),Math.max(0,t.getLong("wave")),Math.max(0,Math.min(kind.budget,t.getInt("spawned"))),kind));
    }
    public static SwarmData load(CompoundTag root,HolderLookup.Provider lookup){
        SwarmData data=new SwarmData();data.nextEvent=Math.max(0,root.getLong("next"));
        data.automatic=!root.contains("automatic")||root.getBoolean("automatic");
        int next=root.getInt("nextId");data.nextId=next>=1&&next<=SwarmRules.MAX_ID?next:1;
        if(root.getInt("schema")>=2){
            ListTag list=root.getList("events",Tag.TAG_COMPOUND);
            for(int i=0;i<Math.min(list.size(),SwarmRules.MAX_ACTIVE);i++){
                CompoundTag t=list.getCompound(i);data.readEvent(t,t.getInt("id"));
            }
        }else if(root.contains("active")){data.readEvent(root.getCompound("active"),1);data.nextId=2;}
        return data;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider lookup){
        root.putInt("schema",3);root.putLong("next",nextEvent);root.putBoolean("automatic",automatic);root.putInt("nextId",nextId);
        ListTag list=new ListTag();
        for(Active s:events.values()){
            CompoundTag t=new CompoundTag();t.putInt("id",s.id);t.putString("species",s.species);t.putString("biome",s.biome);t.putLong("center",s.center.asLong());t.putLong("end",s.end);t.putLong("wave",s.nextWave);t.putInt("spawned",s.spawned);t.putInt("kind",s.kind.code);list.add(t);
        }
        root.put("events",list);return root;
    }
}
