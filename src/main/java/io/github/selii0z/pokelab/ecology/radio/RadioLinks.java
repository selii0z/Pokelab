package io.github.selii0z.pokelab.ecology.radio;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import java.util.*;

/** One-way outgoing connections, bound to the exact receiver identity, not only its coordinates. */
public final class RadioLinks {
    public record Target(BlockPos pos,UUID id){}
    public enum Result { ADDED, REMOVED, FULL }
    private UUID identity=UUID.randomUUID();
    private final Map<BlockPos,Target> targets=new LinkedHashMap<>();
    public UUID identity(){return identity;}
    public List<Target> targets(){return List.copyOf(targets.values());}
    public Result toggle(Target target){
        Target old=targets.get(target.pos());
        if(target.equals(old)){targets.remove(target.pos());return Result.REMOVED;}
        if(old==null&&targets.size()>=RadioRules.MAX_LINKS)return Result.FULL;
        targets.put(target.pos(),target);return Result.ADDED;
    }
    public void clear(){targets.clear();}
    public void save(CompoundTag root){
        root.putUUID("radioIdentity",identity);
        ListTag list=new ListTag();
        for(Target t:targets.values()){CompoundTag tag=new CompoundTag();tag.putLong("pos",t.pos().asLong());tag.putUUID("id",t.id());list.add(tag);}
        root.put("radioLinks",list);
    }
    public void load(CompoundTag root){
        if(root.hasUUID("radioIdentity"))identity=root.getUUID("radioIdentity");
        targets.clear();ListTag list=root.getList("radioLinks",Tag.TAG_COMPOUND);
        for(int i=0;i<Math.min(RadioRules.MAX_LINKS,list.size());i++){
            CompoundTag tag=list.getCompound(i);
            if(tag.hasUUID("id")){BlockPos pos=BlockPos.of(tag.getLong("pos"));targets.put(pos,new Target(pos,tag.getUUID("id")));}
        }
    }
}
