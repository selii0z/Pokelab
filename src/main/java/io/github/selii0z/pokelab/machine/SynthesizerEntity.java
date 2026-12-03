package io.github.selii0z.pokelab.machine;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Slots 0–2 are the ingredient positions, slot 8 is the output. Other slots are buffer storage. */
public final class SynthesizerEntity extends BlockEntity implements Container, MenuProvider {
    private final NonNullList<ItemStack> items=NonNullList.withSize(9,ItemStack.EMPTY);
    public static final int ENERGY_CAPACITY=20000, ENERGY_PER_TICK=20;
    private final io.github.selii0z.pokelab.energy.LabEnergyStorage energy=new io.github.selii0z.pokelab.energy.LabEnergyStorage(ENERGY_CAPACITY,80,0,this::setChanged);
    public io.github.selii0z.pokelab.energy.LabEnergyStorage energy(){return energy;}
    private int progress;
    public SynthesizerEntity(BlockPos pos,BlockState state){super(LabContent.SYNTHESIZER_ENTITY.get(),pos,state);}
    public static void tick(Level level,BlockPos pos,BlockState state,SynthesizerEntity machine){
        if(level.isClientSide)return;
        boolean ready=machine.canProcess();
        int old=machine.progress;
        boolean powered=ready && machine.energy.consume(ENERGY_PER_TICK);
        if(!ready)machine.progress=0;
        else if(powered)machine.progress=ProcessingCycle.advance(old,true);
        if(ProcessingCycle.complete(machine.progress)){
            // Revalidate immediately before consuming; all changes run on the server thread.
            if(machine.canProcess()){
                for(int slot=0;slot<3;slot++)machine.items.get(slot).shrink(1);
                if(machine.items.get(8).isEmpty())machine.items.set(8,new ItemStack(LabContent.THERMAL_CATALYST.get()));
                else machine.items.get(8).grow(1);
            }
            machine.progress=0;
        }
        if(old!=machine.progress || ready)machine.setChanged();
        boolean active=powered;
        if(state.getValue(SynthesizerBlock.ACTIVE)!=active)level.setBlock(pos,state.setValue(SynthesizerBlock.ACTIVE,active),3);
    }
    private boolean canProcess(){
        ItemStack out=items.get(8);
        return items.get(0).is(LabContent.SAMPLE.get()) && items.get(1).is(Items.BLAZE_POWDER) && items.get(2).is(Items.REDSTONE)
            && (out.isEmpty() || (ItemStack.isSameItemSameComponents(out,new ItemStack(LabContent.THERMAL_CATALYST.get())) && out.getCount()<Math.min(getMaxStackSize(),out.getMaxStackSize())));
    }
    @Override public boolean canPlaceItem(int slot,ItemStack stack){return SynthesizerMenu.accepts(slot,stack);}
    @Override public int getContainerSize(){return items.size();}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int slot){return items.get(slot);}
    @Override public ItemStack removeItem(int slot,int amount){ItemStack result=ContainerHelper.removeItem(items,slot,amount);if(!result.isEmpty())setChanged();return result;}
    @Override public ItemStack removeItemNoUpdate(int slot){ItemStack result=ContainerHelper.takeItem(items,slot);if(!result.isEmpty())setChanged();return result;}
    @Override public void setItem(int slot,ItemStack stack){items.set(slot,stack);stack.limitSize(Math.min(getMaxStackSize(),stack.getMaxStackSize()));setChanged();}
    @Override public boolean stillValid(Player player){return Container.stillValidBlockEntity(this,player);}
    @Override public void clearContent(){items.clear();progress=0;setChanged();}
    @Override public Component getDisplayName(){return Component.translatable("block.pokelab.thermal_synthesizer");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){return new SynthesizerMenu(id,inventory,this,new DataSlot(){
            @Override public int get(){return progress;}
            @Override public void set(int value){/* server progress is controlled only by tick */}
        },new DataSlot(){
            @Override public int get(){return energy.getEnergyStored();}
            @Override public void set(int value){/* server-owned FE */}
        });}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);ContainerHelper.saveAllItems(tag,items,lookup);tag.putInt("progress",progress);tag.putInt("energy",energy.getEnergyStored());
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);items.clear();ContainerHelper.loadAllItems(tag,items,lookup);progress=ProcessingCycle.restore(tag.getInt("progress"));energy.restore(tag.getInt("energy"));
    }
}
