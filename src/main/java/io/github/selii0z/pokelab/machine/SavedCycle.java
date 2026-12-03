package io.github.selii0z.pokelab.machine;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
/** The saved input copy is a validation fingerprint, never an additional inventory or drop. */
public final class SavedCycle {
    private SavedCycle(){}
    public static void save(CompoundTag root,HolderLookup.Provider lookup,boolean running,int progress,NonNullList<ItemStack> snapshot){
        root.remove("processingCycle");
        if(!running)return;
        var tag=new CompoundTag();
        tag.putInt("schema",1);tag.putBoolean("running",true);tag.putInt("progress",progress);
        ContainerHelper.saveAllItems(tag,snapshot,lookup);
        root.put("processingCycle",tag);
    }
    public static int restore(CompoundTag root,HolderLookup.Provider lookup,int duration,boolean ready,NonNullList<ItemStack> items,NonNullList<ItemStack> snapshot){
        snapshot.clear();
        if(!root.contains("processingCycle",Tag.TAG_COMPOUND))return -1;
        var tag=root.getCompound("processingCycle");
        if(!tag.contains("schema",Tag.TAG_INT)||!tag.contains("progress",Tag.TAG_INT)||!tag.contains("running",Tag.TAG_BYTE)||!tag.contains("Items",Tag.TAG_LIST))return -1;
        ContainerHelper.loadAllItems(tag,snapshot,lookup);
        boolean unchanged=items.size()>=snapshot.size();
        for(int i=0;unchanged&&i<snapshot.size();i++)unchanged=ItemStack.matches(items.get(i),snapshot.get(i));
        int progress=CycleRecovery.restore(tag.getInt("schema"),tag.getBoolean("running"),tag.getInt("progress"),duration,ready,unchanged);
        if(progress<0)snapshot.clear();
        return progress;
    }
}
