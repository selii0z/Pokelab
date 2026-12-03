package io.github.selii0z.pokelab.security;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.Player;
public final class MachineAccess {
    private UUID owner;
    private final MachineAudit audit=new MachineAudit();
    public MachineAudit audit(){return audit;}
    public void record(net.minecraft.server.level.ServerPlayer p,MachineAudit.Kind kind,String detail){audit.add(p.serverLevel().getServer().overworld().getGameTime(),p.getUUID(),p.getGameProfile().getName(),kind,detail);}
    private String label="";
    public String label(){return label;}
    public boolean setLabel(String raw){String value=io.github.selii0z.pokelab.energy.LabNames.validate(raw);if(value==null)return false;label=value;return true;}
    private boolean shared,external,productionHeld,collectiveHeld;
    private int productionGroup;
    public boolean productionHeld(){return io.github.selii0z.pokelab.energy.ProductionGroups.held(productionHeld,collectiveHeld);}
    public boolean individualHeld(){return productionHeld;}
    public boolean collectiveHeld(){return collectiveHeld;}
    public void setCollectiveHeld(boolean value){collectiveHeld=value;}
    public int productionGroup(){return productionGroup;}
    public void cycleProductionGroup(){productionGroup=io.github.selii0z.pokelab.energy.ProductionGroups.next(productionGroup);}
    public void setProductionHeld(boolean value){productionHeld=value;}
    private final Set<UUID> trusted=new LinkedHashSet<>();
    public UUID owner(){return owner;}
    public boolean shared(){return owner==null||shared;}
    public boolean external(){return owner==null||external;}
    public Set<UUID> trusted(){return Set.copyOf(trusted);}
    public boolean manages(Player p){return p.hasPermissions(2)||p.getUUID().equals(owner);}
    public boolean configures(Player p){return owner==null||manages(p)||trusted.contains(p.getUUID());}
    public boolean accesses(Player p){return shared()||configures(p);}
    public boolean canBreak(Player p){return owner==null||manages(p);}
    public boolean assign(UUID id){if(owner!=null||id==null)return false;owner=id;shared=false;external=false;trusted.clear();return true;}
    public void setShared(boolean v){shared=v;}
    public void setExternal(boolean v){external=v;}
    public boolean trust(UUID id){return owner!=null&&id!=null&&!owner.equals(id)&&trusted.size()<32&&trusted.add(id);}
    public boolean revoke(UUID id){return trusted.remove(id);}
    public void save(CompoundTag root){
        var tag=new CompoundTag();if(owner!=null)tag.putUUID("owner",owner);
        tag.putBoolean("shared",shared);tag.putBoolean("external",external);tag.putBoolean("productionHeld",productionHeld);tag.putBoolean("collectiveHeld",collectiveHeld);tag.putInt("productionGroup",productionGroup);tag.putString("label",label);
        var list=new ListTag();for(UUID id:trusted)list.add(StringTag.valueOf(id.toString()));tag.put("trusted",list);var log=new ListTag();for(var e:audit.oldest()){var t=new CompoundTag();t.putLong("tick",e.tick());t.putUUID("actor",e.actor());t.putString("name",e.name());t.putInt("kind",e.kind().ordinal());t.putString("detail",e.detail());log.add(t);}tag.put("audit",log);root.put("machineAccess",tag);
    }
    public void load(CompoundTag root){
        var tag=root.getCompound("machineAccess");owner=tag.hasUUID("owner")?tag.getUUID("owner"):null;
        shared=tag.getBoolean("shared");external=tag.getBoolean("external");productionHeld=tag.getBoolean("productionHeld");collectiveHeld=tag.getBoolean("collectiveHeld");productionGroup=io.github.selii0z.pokelab.energy.ProductionGroups.restore(tag.getInt("productionGroup"));label=io.github.selii0z.pokelab.energy.LabNames.restore(tag.getString("label"));trusted.clear();
        audit.clear();var log=tag.getList("audit",Tag.TAG_COMPOUND);for(int i=Math.max(0,log.size()-MachineAudit.LIMIT);i<log.size();i++){var t=log.getCompound(i);if(t.hasUUID("actor")&&t.contains("kind",Tag.TAG_INT))audit.add(t.getLong("tick"),t.getUUID("actor"),t.getString("name"),MachineAudit.Kind.byId(t.getInt("kind")),t.getString("detail"));}
        var list=tag.getList("trusted",Tag.TAG_STRING);for(int i=0;i<Math.min(32,list.size());i++)try{trust(UUID.fromString(list.getString(i)));}catch(IllegalArgumentException ignored){}
    }
}
