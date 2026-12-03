package io.github.selii0z.pokelab.ecology;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class SwarmData extends SavedData {
    private static final Factory<SwarmData> FACTORY=new Factory<>(SwarmData::new,SwarmData::load);
    public record Active(String species,String biome,BlockPos center,long end,long nextWave,int spawned){}
    private Active active;
    private long nextEvent;
    private boolean automatic=true;
    public static SwarmData get(ServerLevel level){return level.getDataStorage().computeIfAbsent(FACTORY,"pokelab_swarms");}
    public Active active(){return active;}
    public long nextEvent(){return nextEvent;}
    public boolean automatic(){return automatic;}
    public void automatic(boolean value){automatic=value;setDirty();}
    public void schedule(long tick){nextEvent=tick;setDirty();}
    public void start(String species,String biome,BlockPos center,long now){
        active=new Active(species,biome,center.immutable(),now+SwarmRules.DURATION,now,0);setDirty();
    }
    public void wave(long now,int spawned){
        if(active!=null){active=new Active(active.species,active.biome,active.center,active.end,now+SwarmRules.WAVE_INTERVAL,Math.min(SwarmRules.BUDGET,active.spawned+Math.max(0,spawned)));setDirty();}
    }
    public void stop(long now){active=null;nextEvent=now+SwarmRules.INTERVAL;setDirty();}
    public static SwarmData load(CompoundTag root,HolderLookup.Provider lookup){
        SwarmData data=new SwarmData();data.nextEvent=Math.max(0,root.getLong("next"));
        data.automatic=!root.contains("automatic")||root.getBoolean("automatic");
        if(root.contains("active")){
            CompoundTag t=root.getCompound("active");String species=t.getString("species");
            if(SwarmRules.validSpecies(species)&&t.getLong("end")>0)
                data.active=new Active(species,t.getString("biome"),BlockPos.of(t.getLong("center")),t.getLong("end"),Math.max(0,t.getLong("wave")),Math.max(0,Math.min(SwarmRules.BUDGET,t.getInt("spawned"))));
        }
        return data;
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider lookup){
        root.putInt("schema",1);root.putLong("next",nextEvent);root.putBoolean("automatic",automatic);
        if(active!=null){CompoundTag t=new CompoundTag();t.putString("species",active.species);t.putString("biome",active.biome);t.putLong("center",active.center.asLong());t.putLong("end",active.end);t.putLong("wave",active.nextWave);t.putInt("spawned",active.spawned);root.put("active",t);}
        return root;
    }
}
