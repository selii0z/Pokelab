package io.github.selii0z.pokelab.paleontology;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.energy.LabEnergyStorage;
import io.github.selii0z.pokelab.research.ResearchData;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.*;

public final class FossilStationEntity extends BlockEntity implements Container,MenuProvider {
    private final NonNullList<ItemStack> items=NonNullList.withSize(FossilRules.SLOTS,ItemStack.EMPTY),snapshot=NonNullList.withSize(FossilRules.SLOTS,ItemStack.EMPTY);
    private final LabEnergyStorage energy=new LabEnergyStorage(FossilRules.CAPACITY,80,0,this::setChanged);
    private int progress;
    private boolean running,powered;
    private FossilReport report;
    public FossilStationEntity(BlockPos pos,BlockState state){super(LabContent.FOSSIL_STATION_ENTITY.get(),pos,state);}
    public LabEnergyStorage energy(){return energy;}
    public int progress(){return progress;}
    public int status(){return running?(powered?1:2):report!=null&&unchanged()?3:0;}
    private boolean unchanged(){for(int i=0;i<items.size();i++)if(!ItemStack.matches(items.get(i),snapshot.get(i)))return false;return true;}
    private void reset(){progress=0;running=powered=false;report=null;snapshot.clear();setChanged();}
    private List<ItemStack> samples(){List<ItemStack> list=new ArrayList<>();for(ItemStack stack:items)if(!stack.isEmpty())list.add(stack.copy());return list;}
    public boolean start(){
        if(running||isEmpty()||samples().stream().anyMatch(s->!FossilReport.accepts(s)||s.getCount()!=1))return false;
        reset();for(int i=0;i<items.size();i++)snapshot.set(i,items.get(i).copy());running=true;setChanged();return true;
    }
    public FossilReport report(){return unchanged()?report:null;}
    public boolean register(ServerPlayer p){
        if(!FossilStationBlock.allowed(p)||!stillValid(p)||report()==null||report.status()!=FossilReport.COMPLETE)return false;
        // Re-read the live registry so a datapack reload cannot award a stale combination.
        var current=FossilReport.read(samples());
        if(current.status()!=FossilReport.COMPLETE||!current.equals(report))return false;
        return ResearchData.get(p.serverLevel().getServer()).recordFossil(p.getUUID(),current.id());
    }
    public static void tick(Level level,BlockPos pos,BlockState state,FossilStationEntity machine){
        if(level.isClientSide)return;
        if((machine.running||machine.report!=null)&&!machine.unchanged())machine.reset();
        machine.powered=machine.running&&machine.energy.consume(FossilRules.COST);
        if(machine.powered){
            if(machine.progress==0)io.github.selii0z.pokelab.sound.LabSounds.start(level,pos,1.05f);
            io.github.selii0z.pokelab.sound.LabSounds.ambient(level,pos,true,io.github.selii0z.pokelab.sound.LabSounds.FOSSIL,0.9f);
            machine.progress=FossilRules.advance(machine.progress,true);machine.setChanged();
            if(machine.progress>=FossilRules.TICKS){machine.report=FossilReport.read(machine.samples());io.github.selii0z.pokelab.sound.LabSounds.complete(level,pos,1.05f);machine.running=false;machine.powered=false;machine.setChanged();}
        }
        if(state.getValue(FossilStationBlock.ACTIVE)!=machine.powered)level.setBlock(pos,state.setValue(FossilStationBlock.ACTIVE,machine.powered),3);
    }
    @Override public int getContainerSize(){return items.size();}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int i){return items.get(i);}
    @Override public ItemStack removeItem(int i,int amount){ItemStack result=ContainerHelper.removeItem(items,i,amount);if(!result.isEmpty())reset();return result;}
    @Override public ItemStack removeItemNoUpdate(int i){ItemStack result=ContainerHelper.takeItem(items,i);if(!result.isEmpty())reset();return result;}
    @Override public void setItem(int i,ItemStack stack){if(!ItemStack.matches(items.get(i),stack))reset();items.set(i,stack);setChanged();}
    @Override public boolean canPlaceItem(int i,ItemStack stack){return FossilReport.accepts(stack);}
    @Override public boolean stillValid(Player p){return Container.stillValidBlockEntity(this,p);}
    @Override public void clearContent(){items.clear();reset();}
    @Override public Component getDisplayName(){return Component.translatable("block.pokelab.fossil_research_station");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){return new FossilStationMenu(id,inventory,this);}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);ContainerHelper.saveAllItems(tag,items,lookup);tag.putInt("energy",energy.getEnergyStored());io.github.selii0z.pokelab.machine.SavedCycle.save(tag,lookup,running,progress,snapshot);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);items.clear();ContainerHelper.loadAllItems(tag,items,lookup);energy.restore(tag.getInt("energy"));reset();int restored=io.github.selii0z.pokelab.machine.SavedCycle.restore(tag,lookup,FossilRules.TICKS,!isEmpty()&&samples().stream().allMatch(s->FossilReport.accepts(s)&&s.getCount()==1),items,snapshot);if(restored>=0){running=true;progress=restored;}}
}
