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
    public static final int CAPACITY=20000, COST=200;
    private final NonNullList<ItemStack> items=NonNullList.withSize(2,ItemStack.EMPTY);
    private final LabEnergyStorage energy=new LabEnergyStorage(CAPACITY,80,0,this::setChanged);
    private int boostTicks;
    public IncubatorEntity(BlockPos pos,BlockState state){super(LabContent.INCUBATOR_ENTITY.get(),pos,state);}
    public LabEnergyStorage energy(){return energy;}
    public static void tick(Level level,BlockPos pos,BlockState state,IncubatorEntity machine){
        if(level.isClientSide||Math.floorMod(level.getGameTime(),IncubationMath.STEP)!=0)return;
        ItemStack egg=machine.items.get(0);
        boolean occupied=!egg.isEmpty();
        boolean running=false;
        if(EggTimer.remaining(egg)>0&&machine.energy.consume(COST)){
            if(machine.boostTicks==0&&machine.items.get(1).is(LabContent.THERMAL_CATALYST.get())){
                machine.items.get(1).shrink(1);machine.boostTicks=IncubationMath.BOOST_DURATION;
            }
            boolean boosted=machine.boostTicks>0;
            running=EggTimer.advance(egg,IncubationMath.step(boosted));
            if(boosted)machine.boostTicks=IncubationMath.useBoost(machine.boostTicks);
            machine.setChanged();
        }
        // Never hatch or replace the egg: Cobbreeding performs the actual hatch in player inventory.
        BlockState next=state.setValue(IncubatorBlock.ACTIVE,running).setValue(IncubatorBlock.OCCUPIED,occupied);
        if(!next.equals(state))level.setBlock(pos,next,3);
    }
    public static boolean accepts(int slot,ItemStack stack){return slot==0?EggTimer.accepts(stack):slot==1&&stack.is(LabContent.THERMAL_CATALYST.get());}
    @Override public boolean canPlaceItem(int slot,ItemStack stack){return accepts(slot,stack);}
    @Override public int getContainerSize(){return items.size();}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int slot){return items.get(slot);}
    @Override public ItemStack removeItem(int slot,int amount){var result=ContainerHelper.removeItem(items,slot,amount);if(!result.isEmpty())setChanged();return result;}
    @Override public ItemStack removeItemNoUpdate(int slot){var result=ContainerHelper.takeItem(items,slot);if(!result.isEmpty())setChanged();return result;}
    @Override public void setItem(int slot,ItemStack stack){items.set(slot,stack);stack.limitSize(slot==0?1:Math.min(getMaxStackSize(),stack.getMaxStackSize()));setChanged();}
    @Override public boolean stillValid(Player player){return Container.stillValidBlockEntity(this,player);}
    @Override public void clearContent(){items.clear();setChanged();}
    @Override public Component getDisplayName(){return Component.translatable("block.pokelab.incubator_mk1");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){
        return new IncubatorMenu(id,inventory,this,new DataSlot(){public int get(){return energy.getEnergyStored();}public void set(int value){}},new DataSlot(){public int get(){return boostTicks;}public void set(int value){}});
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);ContainerHelper.saveAllItems(tag,items,lookup);tag.putInt("energy",energy.getEnergyStored());tag.putInt("boost",boostTicks);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);items.clear();ContainerHelper.loadAllItems(tag,items,lookup);energy.restore(tag.getInt("energy"));boostTicks=IncubationMath.restoreBoost(tag.getInt("boost"));
    }
}
