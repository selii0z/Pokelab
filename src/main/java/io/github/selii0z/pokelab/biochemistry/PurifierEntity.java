package io.github.selii0z.pokelab.biochemistry;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.security.*;
import io.github.selii0z.pokelab.automation.AutomationConfig;
import io.github.selii0z.pokelab.energy.LabEnergyStorage;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class PurifierEntity extends BlockEntity implements WorldlyContainer,MenuProvider,SecuredMachine {
    private final MachineAccess security=new MachineAccess();
    @Override public MachineAccess security(){return security;}
    @Override public boolean productionResearch(net.minecraft.server.level.ServerPlayer player){return PurifierBlock.allowed(player);}
    private final NonNullList<ItemStack> items=NonNullList.withSize(4,ItemStack.EMPTY),snapshot=NonNullList.withSize(3,ItemStack.EMPTY);
    private final LabEnergyStorage energy=new LabEnergyStorage(PurificationRules.CAPACITY,80,0,this::setChanged);
    private int progress;
    private boolean running,powered,automatic;
    private final AutomationConfig configuration=new AutomationConfig();
    public PurifierEntity(BlockPos pos,BlockState state){super(LabContent.PURIFIER_ENTITY.get(),pos,state);}
    public static boolean accepts(int slot,ItemStack stack){
        if(stack.isEmpty())return false;
        return switch(slot){case 0->stack.is(LabContent.PRESERVED_BIOMATERIAL.get());case 1->stack.is(LabContent.ANCIENT_FRAGMENT.get());case 2->stack.is(LabContent.THERMAL_CATALYST.get());default->false;};
    }
    public int faceMask(){return configuration.faces();}
    public int redstoneMode(){return configuration.redstone();}
    public void cycleFace(int index){configuration.cycle(index);setChanged();}
    public void cycleRedstone(){configuration.cycleRedstone();setChanged();}
    public boolean signalPermits(){return level!=null&&configuration.permits(level.hasNeighborSignal(worldPosition));}
    public boolean automatic(){return automatic;}
    public void toggleAutomatic(){automatic=!automatic;setChanged();}
    private boolean automationLive(){return level!=null&&!level.isClientSide&&!isRemoved()&&level.hasChunkAt(worldPosition)&&level.getBlockEntity(worldPosition)==this;}
    public net.neoforged.neoforge.items.IItemHandler itemPort(Direction side){return side==null?null:new io.github.selii0z.pokelab.automation.AutomationPort(this,this,side,3);}
    @Override public int[] getSlotsForFace(Direction side){
        return side==null||!security.external()?new int[0]:configuration.slots(automatic,side.ordinal(),3);
    }
    @Override public boolean canPlaceItemThroughFace(int slot,ItemStack stack,Direction side){
        return side!=null&&security.external()&&automationLive()&&configuration.role(side.ordinal())==AutomationConfig.INPUT&&io.github.selii0z.pokelab.automation.AutomationRules.input(automatic,running,false,slot,3)&&canPlaceItem(slot,stack);
    }
    @Override public boolean canTakeItemThroughFace(int slot,ItemStack stack,Direction side){
        return side!=null&&security.external()&&automationLive()&&configuration.role(side.ordinal())==AutomationConfig.OUTPUT&&io.github.selii0z.pokelab.automation.AutomationRules.output(automatic,true,slot,3);
    }
    public LabEnergyStorage energy(){return energy;}
    public int progress(){return progress;}
    public int status(){return running?(powered?1:2):0;}
    private int count(int slot){return accepts(slot,items.get(slot))?items.get(slot).getCount():0;}
    private boolean ready(){return PurificationRules.ready(count(0),count(1),count(2),items.get(3).isEmpty());}
    private boolean unchanged(){for(int i=0;i<3;i++)if(!ItemStack.matches(items.get(i),snapshot.get(i)))return false;return true;}
    private void reset(){running=powered=false;progress=0;snapshot.clear();setChanged();}
    public boolean start(){
        if(security.productionHeld())return false;
        if(running||!ready())return false;
        for(int i=0;i<3;i++)snapshot.set(i,items.get(i).copy());running=true;progress=0;setChanged();return true;
    }
    public static void tick(Level level,BlockPos pos,BlockState state,PurifierEntity machine){
        if(level.isClientSide)return;
        if(io.github.selii0z.pokelab.automation.AutomationRules.shouldStart(machine.automatic,machine.running,level.getGameTime())&&machine.signalPermits())machine.start();
        if(machine.running&&(!machine.ready()||!machine.unchanged()))machine.reset();
        machine.powered=machine.running&&machine.energy.consume(PurificationRules.COST);
        if(machine.powered){
            if(machine.progress==0)io.github.selii0z.pokelab.sound.LabSounds.start(level,pos,0.9f);
            machine.progress=PurificationRules.advance(machine.progress,true);machine.setChanged();
            if(machine.progress>=PurificationRules.TICKS){
                if(machine.ready()&&machine.unchanged()){
                    for(int i=0;i<3;i++)machine.items.get(i).shrink(PurificationRules.required(i));
                    machine.items.set(3,new ItemStack(LabContent.PURIFIED_BIOMATERIAL.get()));
                io.github.selii0z.pokelab.sound.LabSounds.complete(level,pos,0.9f);
                }
                machine.reset();
            }
        }
        io.github.selii0z.pokelab.sound.LabSounds.ambient(level,pos,machine.powered,io.github.selii0z.pokelab.sound.LabSounds.PURIFIER,0.9f);
        if(state.getValue(PurifierBlock.ACTIVE)!=machine.powered)level.setBlock(pos,state.setValue(PurifierBlock.ACTIVE,machine.powered),3);
    }
    @Override public int getContainerSize(){return items.size();}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int i){return items.get(i);}
    @Override public ItemStack removeItem(int i,int amount){ItemStack out=ContainerHelper.removeItem(items,i,amount);if(!out.isEmpty()){if(i<3)reset();else setChanged();}return out;}
    @Override public ItemStack removeItemNoUpdate(int i){ItemStack out=ContainerHelper.takeItem(items,i);if(!out.isEmpty()){if(i<3)reset();else setChanged();}return out;}
    @Override public void setItem(int i,ItemStack stack){if(i<3&&!ItemStack.matches(items.get(i),stack))reset();items.set(i,stack);stack.limitSize(Math.min(getMaxStackSize(),stack.getMaxStackSize()));setChanged();}
    @Override public boolean canPlaceItem(int i,ItemStack stack){return accepts(i,stack);}
    @Override public boolean stillValid(Player p){return Container.stillValidBlockEntity(this,p)&&(p.level().isClientSide||security.accesses(p));}
    @Override public void clearContent(){items.clear();reset();}
    @Override public Component getDisplayName(){return Component.translatable("block.pokelab.biomaterial_purifier");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player player){return new PurifierMenu(id,inv,this);}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);security.save(tag);ContainerHelper.saveAllItems(tag,items,lookup);tag.putInt("energy",energy.getEnergyStored());tag.putBoolean("automatic",automatic);tag.putInt("automationFaces",configuration.faces());tag.putInt("automationRedstone",configuration.redstone());io.github.selii0z.pokelab.machine.SavedCycle.save(tag,lookup,running,progress,snapshot);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);security.load(tag);items.clear();ContainerHelper.loadAllItems(tag,items,lookup);energy.restore(tag.getInt("energy"));automatic=tag.getBoolean("automatic");configuration.restore(tag.contains("automationFaces")?tag.getInt("automationFaces"):AutomationConfig.DEFAULT_FACES,tag.getInt("automationRedstone"));reset();int restored=io.github.selii0z.pokelab.machine.SavedCycle.restore(tag,lookup,PurificationRules.TICKS,ready(),items,snapshot);if(restored>=0){running=true;progress=restored;}}
}
