package io.github.selii0z.pokelab.machine;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.security.*;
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
public final class SynthesizerEntity extends BlockEntity implements WorldlyContainer,MenuProvider,SecuredMachine {
    private final MachineAccess security=new MachineAccess();
    @Override public MachineAccess security(){return security;}
    @Override public boolean productionResearch(net.minecraft.server.level.ServerPlayer player){return true;}
    private final NonNullList<ItemStack> items=NonNullList.withSize(9,ItemStack.EMPTY);
    public static final int ENERGY_CAPACITY=20000, ENERGY_PER_TICK=20;
    private final io.github.selii0z.pokelab.energy.LabEnergyStorage energy=new io.github.selii0z.pokelab.energy.LabEnergyStorage(ENERGY_CAPACITY,80,0,this::setChanged);
    public io.github.selii0z.pokelab.energy.LabEnergyStorage energy(){return energy;}
    private int progress;
    private boolean automatic;
    private final io.github.selii0z.pokelab.automation.AutomationConfig configuration=new io.github.selii0z.pokelab.automation.AutomationConfig();
    public SynthesizerEntity(BlockPos pos,BlockState state){super(LabContent.SYNTHESIZER_ENTITY.get(),pos,state);}
    public boolean automatic(){return automatic;}
    public void toggleAutomatic(){automatic=!automatic;setChanged();}
    public int faceMask(){return configuration.faces();}
    public int redstoneMode(){return configuration.redstone();}
    public void cycleFace(int index){configuration.cycle(index);setChanged();}
    public void cycleRedstone(){configuration.cycleRedstone();setChanged();}
    public boolean signalPermits(){return level!=null&&configuration.permits(level.hasNeighborSignal(worldPosition));}
    private boolean automationLive(){return level!=null&&!level.isClientSide&&!isRemoved()&&level.hasChunkAt(worldPosition)&&level.getBlockEntity(worldPosition)==this;}
    public net.neoforged.neoforge.items.IItemHandler itemPort(Direction side){return side==null?null:new io.github.selii0z.pokelab.automation.AutomationPort(this,this,side,8);}
    @Override public int[] getSlotsForFace(Direction side){
        if(!automatic||side==null||!security.external())return new int[0];
        return switch(configuration.role(side.ordinal())){case 1->new int[]{0,1,2};case 2->new int[]{8};default->new int[0];};
    }
    @Override public boolean canPlaceItemThroughFace(int slot,ItemStack stack,Direction side){
        return side!=null&&security.external()&&automationLive()&&automatic&&progress==0&&configuration.role(side.ordinal())==1&&slot>=0&&slot<3&&canPlaceItem(slot,stack);
    }
    @Override public boolean canTakeItemThroughFace(int slot,ItemStack stack,Direction side){
        return side!=null&&security.external()&&automationLive()&&automatic&&configuration.role(side.ordinal())==2&&slot==8;
    }
    public static void tick(Level level,BlockPos pos,BlockState state,SynthesizerEntity machine){
        if(level.isClientSide)return;
        boolean ready=machine.canProcess();
        boolean permitted=machine.progress>0||!machine.security.productionHeld()&&(!machine.automatic||machine.signalPermits());
        int old=machine.progress;
        boolean powered=ready && permitted && machine.energy.consume(ENERGY_PER_TICK);
        if(!ready)machine.progress=0;
        else if(powered)machine.progress=ProcessingCycle.advance(old,true);
        if(powered&&old==0)io.github.selii0z.pokelab.sound.LabSounds.start(level,pos,1.15f);
        if(ProcessingCycle.complete(machine.progress)){
            // Revalidate immediately before consuming; all changes run on the server thread.
            if(machine.canProcess()){
                for(int slot=0;slot<3;slot++)machine.items.get(slot).shrink(1);
                if(machine.items.get(8).isEmpty())machine.items.set(8,new ItemStack(LabContent.THERMAL_CATALYST.get()));
                else machine.items.get(8).grow(1);
                io.github.selii0z.pokelab.sound.LabSounds.complete(level,pos,1.15f);
            }
            machine.progress=0;
        }
        if(old!=machine.progress || powered)machine.setChanged();
        boolean active=powered;
        io.github.selii0z.pokelab.sound.LabSounds.ambient(level,pos,active,io.github.selii0z.pokelab.sound.LabSounds.SYNTHESIZER,1.15f);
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
    @Override public boolean stillValid(Player player){return Container.stillValidBlockEntity(this,player)&&(player.level().isClientSide||security.accesses(player));}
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
        super.saveAdditional(tag,lookup);security.save(tag);ContainerHelper.saveAllItems(tag,items,lookup);tag.putInt("progress",progress);tag.putInt("energy",energy.getEnergyStored());tag.putBoolean("automatic",automatic);tag.putInt("automationFaces",configuration.faces());tag.putInt("automationRedstone",configuration.redstone());
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);security.load(tag);items.clear();ContainerHelper.loadAllItems(tag,items,lookup);progress=ProcessingCycle.restore(tag.getInt("progress"));energy.restore(tag.getInt("energy"));automatic=tag.getBoolean("automatic");configuration.restore(tag.contains("automationFaces")?tag.getInt("automationFaces"):io.github.selii0z.pokelab.automation.AutomationConfig.DEFAULT_FACES,tag.getInt("automationRedstone"));
    }
}
