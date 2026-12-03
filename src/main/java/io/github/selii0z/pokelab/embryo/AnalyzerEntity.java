package io.github.selii0z.pokelab.embryo;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.energy.LabEnergyStorage;
import io.github.selii0z.pokelab.incubation.EggTimer;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import java.util.Arrays;

public final class AnalyzerEntity extends BlockEntity implements Container,MenuProvider {
    private final NonNullList<ItemStack> items=NonNullList.withSize(AnalysisRules.SLOTS,ItemStack.EMPTY);
    private final NonNullList<ItemStack> snapshot=NonNullList.withSize(AnalysisRules.SLOTS,ItemStack.EMPTY);
    private final EggReport[] reports=new EggReport[AnalysisRules.SLOTS];
    private final LabEnergyStorage energy=new LabEnergyStorage(AnalysisRules.CAPACITY,80,0,this::setChanged);
    private int progress,pendingMask;private boolean running,complete,powered;
    public AnalyzerEntity(BlockPos pos,BlockState state){super(LabContent.ANALYZER_ENTITY.get(),pos,state);}
    public LabEnergyStorage energy(){return energy;}
    public int progress(){return progress;}
    public int status(){return running?(powered?1:3):complete?2:0;}
    private boolean unchanged(){
        for(int i=0;i<items.size();i++)if(!ItemStack.matches(items.get(i),snapshot.get(i)))return false;
        return true;
    }
    private void reset(){progress=0;pendingMask=0;running=false;complete=false;powered=false;Arrays.fill(reports,null);snapshot.clear();}
    private void changed(){reset();setChanged();}
    private void invalidateChanged(){
        if(running){if(!unchanged())changed();return;}
        if(!complete)return;
        boolean any=false;
        for(int i=0;i<items.size();i++){
            if(!ItemStack.matches(items.get(i),snapshot.get(i))){reports[i]=null;pendingMask&=~(1<<i);snapshot.set(i,ItemStack.EMPTY);}
            if(reports[i]!=null||(pendingMask&(1<<i))!=0)any=true;
        }
        if(!any)reset();
    }
    private void slotChanged(int slot){
        if(running)reset();
        else if(complete){pendingMask&=~(1<<slot);reports[slot]=null;snapshot.set(slot,ItemStack.EMPTY);invalidateChanged();}
        setChanged();
    }
    public boolean start(){
        if(running||isEmpty())return false;
        for(ItemStack item:items)if(!item.isEmpty()&&!EggTimer.accepts(item))return false;
        reset();for(int i=0;i<items.size();i++)snapshot.set(i,items.get(i).copy());running=true;setChanged();return true;
    }
    public EggReport report(int slot){
        return complete&&AnalysisRules.validSlot(slot)&&ItemStack.matches(items.get(slot),snapshot.get(slot))?reports[slot]:null;
    }
    public static void tick(Level level,BlockPos pos,BlockState state,AnalyzerEntity m){
        if(level.isClientSide)return;
        m.invalidateChanged();
        // Recreate reports only on the logical server, from the original stored eggs.
        if(m.pendingMask!=0){
            int mask=m.pendingMask;m.pendingMask=0;
            for(int i=0;i<m.items.size();i++)if((mask&(1<<i))!=0&&!m.items.get(i).isEmpty()&&ItemStack.matches(m.items.get(i),m.snapshot.get(i)))m.reports[i]=EggReport.read(m.items.get(i));
            m.invalidateChanged();
        }
        boolean powered=m.running&&m.energy.consume(AnalysisRules.COST);m.powered=powered;
        if(m.running){
            m.progress=AnalysisRules.advance(m.progress,true,powered);
            if(m.progress>=AnalysisRules.TICKS){
                for(int i=0;i<m.items.size();i++)if(!m.items.get(i).isEmpty())m.reports[i]=EggReport.read(m.items.get(i));
                m.running=false;m.complete=true;
                level.playSound(null,pos,SoundEvents.EXPERIENCE_ORB_PICKUP,SoundSource.BLOCKS,0.6f,1.3f);
            }
            if(powered)m.setChanged();
        }
        boolean active=powered&&m.running;
        int phase=active?AnalysisRules.scanPhase(m.progress):0;
        if(state.getValue(AnalyzerBlock.ACTIVE)!=active||state.getValue(AnalyzerBlock.PHASE)!=phase)level.setBlock(pos,state.setValue(AnalyzerBlock.ACTIVE,active).setValue(AnalyzerBlock.PHASE,phase),3);
    }
    @Override public int getContainerSize(){return items.size();}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int slot){return items.get(slot);}
    @Override public boolean canPlaceItem(int slot,ItemStack stack){return AnalysisRules.validSlot(slot)&&EggTimer.accepts(stack);}
    @Override public ItemStack removeItem(int slot,int amount){var result=ContainerHelper.removeItem(items,slot,amount);if(!result.isEmpty())slotChanged(slot);return result;}
    @Override public ItemStack removeItemNoUpdate(int slot){var result=ContainerHelper.takeItem(items,slot);if(!result.isEmpty())slotChanged(slot);return result;}
    @Override public void setItem(int slot,ItemStack stack){boolean different=!ItemStack.matches(items.get(slot),stack);items.set(slot,stack);if(different)slotChanged(slot);else setChanged();}
    @Override public boolean stillValid(Player player){return Container.stillValidBlockEntity(this,player);}
    @Override public void clearContent(){items.clear();changed();}
    @Override public Component getDisplayName(){return Component.translatable("block.pokelab.embryo_analyzer");}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){return new AnalyzerMenu(id,inventory,this);}
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);ContainerHelper.saveAllItems(tag,items,lookup);tag.putInt("energy",energy.getEnergyStored());
        // Save only scan state, never decrypted report fields or secret keys.
        tag.putInt("scanSchema",1);
        if(running&&unchanged()&&!isEmpty()){tag.putBoolean("scanRunning",true);tag.putInt("scanProgress",AnalysisRules.restoreProgress(progress));}
        else if(complete){
            int mask=0;
            for(int i=0;i<items.size();i++)if(!items.get(i).isEmpty()&&ItemStack.matches(items.get(i),snapshot.get(i))&&(reports[i]!=null&&reports[i].available()||(pendingMask&(1<<i))!=0))mask|=1<<i;
            tag.putInt("analyzedMask",AnalysisRules.safeMask(mask));
        }
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);items.clear();ContainerHelper.loadAllItems(tag,items,lookup);energy.restore(tag.getInt("energy"));reset();
        if(tag.getInt("scanSchema")!=1)return;
        if(tag.getBoolean("scanRunning")&&!isEmpty()){
            for(ItemStack item:items)if(!item.isEmpty()&&!EggTimer.accepts(item))return;
            for(int i=0;i<items.size();i++)snapshot.set(i,items.get(i).copy());
            running=true;progress=AnalysisRules.restoreProgress(tag.getInt("scanProgress"));return;
        }
        int mask=AnalysisRules.safeMask(tag.getInt("analyzedMask"));
        for(int i=0;i<items.size();i++)if((mask&(1<<i))!=0&&EggTimer.accepts(items.get(i))){
            pendingMask|=1<<i;snapshot.set(i,items.get(i).copy());
        }
        complete=pendingMask!=0;progress=complete?AnalysisRules.TICKS:0;
    }
}
