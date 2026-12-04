package io.github.selii0z.pokelab.chromatology;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import io.github.selii0z.pokelab.chromatology.ExceptionalCycle.*;
import io.github.selii0z.pokelab.chromatology.ExceptionalCrystallizationRules.Recipe;
import io.github.selii0z.pokelab.energy.EnergyBuffer;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Unregistered experimental server-side storage. All methods must be called on
 * the owning server thread. Future block entity owns permissions, recipe
 * approval, lifecycle and dirty callback; no item or energy capability exposed.
 * No mutable ItemStack escapes this object.
 */
final class ExceptionalChamberStorage {
    static final int INPUTS=108, OUTPUT=INPUTS, CAPACITY=5_000_000, RECEIVE=1000;
    enum State { IDLE, RUNNING, NO_POWER, BLOCKED, INVALID, COMPLETE }
    private NonNullList<ItemStack> items=NonNullList.withSize(INPUTS+1,ItemStack.EMPTY);
    private final EnergyBuffer energy=new EnergyBuffer(CAPACITY);
    private final Runnable dirty;
    private Snapshot active;
    private ExceptionalCheckpoint.Saved pending;
    private boolean invalid;
    private long revision;
    long revision(){return revision;}
    private void changedReservation(){revision=Math.incrementExact(revision);dirty.run();}
    private State state=State.IDLE;

    ExceptionalChamberStorage(Runnable dirty){this.dirty=java.util.Objects.requireNonNull(dirty);}
    boolean locked(){return active!=null||pending!=null||invalid;}
    int energy(){return energy.stored();}
    int progress(){return active!=null?active.progress():pending!=null?pending.progress():0;}
    State state(){return state;}
    String recipeId(){return active!=null?active.recipe().id():pending!=null?pending.recipeId():"";}
    boolean outputEmpty(){return items.get(OUTPUT).isEmpty();}
    boolean enoughInputs(Recipe recipe){
        for(var ingredient:recipe.ingredients()){
            int missing=ingredient.count();
            for(int i=0;i<INPUTS&&missing>0;i++)
                if(ExceptionalNativeIngredients.check(ingredient.item(),items.get(i))==ExceptionalIngredientPolicy.Result.ELIGIBLE)
                    missing-=items.get(i).getCount();
            if(missing>0)return false;
        }
        return true;
    }
    ItemStack item(int slot){return items.get(slot).copy();}
    int receive(int amount,boolean simulate){
        int n=energy.receive(Math.min(RECEIVE,amount),simulate);
        if(n>0&&!simulate)dirty.run();
        return n;
    }
    boolean setInput(int slot,ItemStack stack){
        if(slot<0||slot>=INPUTS||locked()||stack.getCount()>stack.getMaxStackSize())return false;
        items.set(slot,stack.copy());changedReservation();return true;
    }
    ItemStack takeOutput(int count){
        if(locked()||count<=0||items.get(OUTPUT).isEmpty())return ItemStack.EMPTY;
        ItemStack result=items.get(OUTPUT).split(count);
        if(!result.isEmpty()){
            if(items.get(OUTPUT).isEmpty())state=State.IDLE;
            changedReservation();
        }
        return result;
    }
    /** Explicit cancellation only after caller checks machine permissions. No refund of spent FE. */
    void cancel(){
        active=null;pending=null;invalid=false;state=State.IDLE;changedReservation();
    }
    static boolean registered(String id){
        ResourceLocation key=ResourceLocation.tryParse(id);
        return key!=null&&BuiltInRegistries.ITEM.containsKey(key)&&BuiltInRegistries.ITEM.get(key)!=Items.AIR;
    }
    static ItemStack output(String id){
        if(ExceptionalCrystallizationRules.RAID.equals(id))return RaidDensNativeOutput.freshCrystal();
        if(!registered(id))return ItemStack.EMPTY;
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)).getDefaultInstance();
    }
    private Gate gate(Gate supplied){
        return new Gate(supplied.unlocked(),supplied.balanceApproved(),supplied.dependenciesVerified(),
                supplied.raidPlacementVerified(),items.get(OUTPUT).isEmpty());
    }
    private List<Stack> projection(HolderLookup.Provider lookup){
        var live=new ArrayList<Stack>(INPUTS);
        for(int i=0;i<INPUTS;i++){
            ItemStack s=items.get(i);
            if(s.isEmpty()){live.add(Stack.EMPTY);continue;}
            if(s.getCount()>s.getMaxStackSize())throw new IllegalStateException("Oversized ingredient");
            ItemStack one=s.copy();one.setCount(1);
            live.add(new Stack(BuiltInRegistries.ITEM.getKey(s.getItem()).toString(),
                    canonical(one.save(lookup)),s.getCount()));
        }
        return List.copyOf(live);
    }
    // Sort compound keys recursively, preserving list order and scalar tag types.
    private static String canonical(Tag tag){
        if(tag instanceof CompoundTag compound){
            var b=new StringBuilder("{");
            for(String key:compound.getAllKeys().stream().sorted().toList()){
                b.append(StringTag.valueOf(key)).append(':').append(canonical(compound.get(key))).append(',');
            }
            return b.append('}').toString();
        }
        if(tag instanceof ListTag list){
            var b=new StringBuilder("[");
            for(Tag value:list)b.append(canonical(value)).append(',');
            return b.append(']').toString();
        }
        return tag.getId()+":"+tag;
    }
    // Eligibility is evaluated from real stacks before constructing the pure plan.
    // Components and counts are fingerprinted together, so no client count can grant approval.
    Predicate<Stack> qualifiedInputs(HolderLookup.Provider lookup){
        var eligible=new java.util.HashSet<Stack>();
        var live=projection(lookup);
        for(int i=0;i<INPUTS;i++){
            Stack stack=live.get(i);
            if(stack.count()>0&&ExceptionalNativeIngredients.check(stack.item(),items.get(i))==ExceptionalIngredientPolicy.Result.ELIGIBLE)
                eligible.add(stack);
        }
        return eligible::contains;
    }
    boolean start(Recipe recipe,Gate supplied,Predicate<Stack> eligible,HolderLookup.Provider lookup){
        if(locked()||recipe==null)return false;
        try{
            active=ExceptionalCycle.start(recipe,projection(lookup),gate(supplied),
                    ExceptionalChamberStorage::registered,eligible).orElse(null);
        }catch(RuntimeException ex){return false;}
        if(active==null)return false;
        state=State.RUNNING;changedReservation();return true;
    }
    /** Missing approval/dependency or output occupied pauses without discarding the checkpoint. */
    void tick(Recipe approved,Gate supplied,Predicate<Stack> eligible,HolderLookup.Provider lookup){
        if(invalid){state=State.INVALID;return;}
        if(!locked())return;
        Gate current=gate(supplied);
        if(approved==null||!current.allows(approved,ExceptionalChamberStorage::registered)){
            state=State.BLOCKED;return;
        }
        if(pending!=null){
            if(!pending.recipeId().equals(approved.id())){state=State.BLOCKED;return;}
            try{
                active=ExceptionalCheckpoint.resume(pending,approved,projection(lookup),current,
                        ExceptionalChamberStorage::registered,eligible).orElse(null);
            }catch(RuntimeException ex){state=State.BLOCKED;return;}
            if(active==null){state=State.BLOCKED;return;}
            pending=null;dirty.run();
        }
        if(!active.recipe().equals(approved)){state=State.BLOCKED;return;}
        // Inputs are exclusively owned and frozen during the cycle. No NBT encoding
        // per tick: reconstruct and compare the real stacks before completion.
        if(active.progress()<approved.durationTicks()){
            if(!energy.consumeExact(approved.energyPerTick())){state=State.NO_POWER;return;}
            active=new Snapshot(active.schema(),approved,active.inputs(),active.debits(),active.progress()+1);
            state=State.RUNNING;dirty.run();
        }
        if(active.progress()==approved.durationTicks())finish(approved,current,eligible,lookup);
    }
    private void finish(Recipe approved,Gate gate,Predicate<Stack> eligible,HolderLookup.Provider lookup){
        NonNullList<ItemStack> next;
        try{
            var plan=ExceptionalCycle.completion(active,approved,projection(lookup),gate,
                    ExceptionalChamberStorage::registered,eligible).orElse(null);
            if(plan==null){state=State.BLOCKED;return;}
            ItemStack result=output(plan.output());
            if(result.isEmpty()){state=State.BLOCKED;return;}
            next=NonNullList.withSize(INPUTS+1,ItemStack.EMPTY);
            for(int i=0;i<INPUTS;i++){
                ItemStack copy=items.get(i).copy();
                copy.setCount(plan.remaining().get(i).count());
                next.set(i,copy.isEmpty()?ItemStack.EMPTY:copy);
            }
            next.set(OUTPUT,result);
        }catch(RuntimeException ex){state=State.BLOCKED;return;}
        // Publish the replacement and clear the reservation on the server thread
        // before any dirty callback or external observer can run.
        items=next;active=null;pending=null;state=State.COMPLETE;changedReservation();
    }
    List<ItemStack> drain(){
        var drops=new ArrayList<ItemStack>();
        for(ItemStack item:items)if(!item.isEmpty())drops.add(item.copy());
        items=NonNullList.withSize(INPUTS+1,ItemStack.EMPTY);
        active=null;pending=null;invalid=false;state=State.IDLE;energy.restore(0);
        changedReservation();return drops;
    }
    void save(CompoundTag root,HolderLookup.Provider lookup){
        ContainerHelper.saveAllItems(root,items,lookup);
        root.putInt("exceptionalEnergy",energy.stored());
        root.remove("exceptionalCycle");root.putBoolean("exceptionalInvalid",invalid);
        var saved=active!=null?ExceptionalCheckpoint.capture(active):pending;
        if(saved!=null)root.put("exceptionalCycle",ExceptionalCheckpointNbt.write(saved));
    }
    void load(CompoundTag root,HolderLookup.Provider lookup){
        revision=Math.incrementExact(revision);
        items=NonNullList.withSize(INPUTS+1,ItemStack.EMPTY);
        ContainerHelper.loadAllItems(root,items,lookup);
        energy.restore(root.getInt("exceptionalEnergy"));
        active=null;pending=null;invalid=root.getBoolean("exceptionalInvalid");
        if(root.contains("exceptionalCycle")){
            if(root.contains("exceptionalCycle",Tag.TAG_COMPOUND))
                pending=ExceptionalCheckpointNbt.read(root.getCompound("exceptionalCycle")).orElse(null);
            if(pending==null)invalid=true;
        }
        state=invalid?State.INVALID:pending!=null?State.BLOCKED:outputEmpty()?State.IDLE:State.COMPLETE;
    }
}
