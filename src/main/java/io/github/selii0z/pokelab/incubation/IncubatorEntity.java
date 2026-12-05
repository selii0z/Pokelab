package io.github.selii0z.pokelab.incubation;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.energy.LabEnergyStorage;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class IncubatorEntity extends BlockEntity implements Container,MenuProvider {
    private final IncubatorTier tier;
    private final NonNullList<ItemStack> items;
    private final LabEnergyStorage energy;
    private int boostTicks,cursor,runningMask;
    public int runningMask(){return runningMask;}
    private void clearRunningSlot(int slot){for(int i=0;i<tier.eggs;i++)if(tier.eggSlot(i)==slot)runningMask&=~(1<<i);}
    public IncubatorEntity(BlockPos pos,BlockState state){
        super(LabContent.INCUBATOR_ENTITY.get(),pos,state);
        tier=state.is(LabContent.INCUBATOR_3.get())?IncubatorTier.MK3:state.is(LabContent.INCUBATOR_2.get())?IncubatorTier.MK2:IncubatorTier.MK1;
        items=NonNullList.withSize(tier.eggs+1,ItemStack.EMPTY);
        energy=new LabEnergyStorage(tier.capacity,tier.receive,0,this::setChanged);
    }
    public LabEnergyStorage energy(){return energy;}
    public static void tick(Level level,BlockPos pos,BlockState state,IncubatorEntity m){
        if(level.isClientSide||Math.floorMod(level.getGameTime(),IncubationMath.STEP)!=0)return;
        boolean occupied=false,running=false;
        int start=m.cursor;
        m.runningMask=0;
        for(int i=0;i<m.tier.eggs;i++){
            int index=m.tier.nextIndex(start,i);
            ItemStack egg=m.items.get(m.tier.eggSlot(index));
            occupied|=!egg.isEmpty();
            if(EggTimer.remaining(egg)<=0||!m.energy.consume(m.tier.cost()))continue;
            if(m.boostTicks==0&&m.items.get(1).is(LabContent.THERMAL_CATALYST.get())){
                m.items.get(1).shrink(1);m.boostTicks=IncubationMath.BOOST_DURATION;
            }
            // Replace the stack after the timer update so the container also notices component changes.
            ItemStack updated=egg.copy();
            if(EggTimer.advance(updated,m.tier.step(m.boostTicks>0))){
                m.items.set(m.tier.eggSlot(index),updated);
                m.runningMask|=1<<index;
                running=true;
                m.cursor=m.tier.nextIndex(index,1);
            }
        }
        // Catalyst boosts the current batch, not each egg separately. Drain only when processing occurs.
        if(running){if(m.boostTicks>0)m.boostTicks=IncubationMath.useBoost(m.boostTicks);m.setChanged();}
        BlockState next=state.setValue(IncubatorBlock.ACTIVE,running).setValue(IncubatorBlock.OCCUPIED,occupied);
        if(!next.equals(state))level.setBlock(pos,next,3);
    }
    @Override public boolean canPlaceItem(int slot,ItemStack stack){
        if(slot<0||slot>=items.size())return false;
        return slot==1?stack.is(LabContent.THERMAL_CATALYST.get()):EggTimer.accepts(stack);
    }
    @Override public int getContainerSize(){return items.size();}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int slot){return items.get(slot);}
    @Override public ItemStack removeItem(int slot,int amount){var result=ContainerHelper.removeItem(items,slot,amount);if(!result.isEmpty()){clearRunningSlot(slot);setChanged();}return result;}
    @Override public ItemStack removeItemNoUpdate(int slot){var result=ContainerHelper.takeItem(items,slot);if(!result.isEmpty()){clearRunningSlot(slot);setChanged();}return result;}
    @Override public void setItem(int slot,ItemStack stack){
        clearRunningSlot(slot);
        items.set(slot,stack.copyWithCount(Math.min(stack.getCount(),slot==1?Math.min(getMaxStackSize(),stack.getMaxStackSize()):1)));setChanged();
    }
    @Override public boolean stillValid(Player player){return Container.stillValidBlockEntity(this,player);}
    @Override public void clearContent(){items.clear();runningMask=0;setChanged();}
    @Override public Component getDisplayName(){return Component.translatable(getBlockState().getBlock().getDescriptionId());}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){
        return new IncubatorMenu(id,inventory,tier,this,
            new DataSlot(){public int get(){return IncubatorTier.lowWord(energy.getEnergyStored());}public void set(int value){}},
            new DataSlot(){public int get(){return IncubatorTier.highWord(energy.getEnergyStored());}public void set(int value){}},
            new DataSlot(){public int get(){return boostTicks;}public void set(int value){}});
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);ContainerHelper.saveAllItems(tag,items,lookup);tag.putInt("energy",energy.getEnergyStored());tag.putInt("boost",boostTicks);tag.putInt("cursor",cursor);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);runningMask=0;items.clear();ContainerHelper.loadAllItems(tag,items,lookup);energy.restore(tag.getInt("energy"));boostTicks=IncubationMath.restoreBoost(tag.getInt("boost"));cursor=tier.nextIndex(tag.getInt("cursor"),0);
    }
}
