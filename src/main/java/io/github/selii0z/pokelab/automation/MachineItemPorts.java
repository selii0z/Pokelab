package io.github.selii0z.pokelab.automation;

import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.energy.MachineEnergyPorts;
import io.github.selii0z.pokelab.machine.*;
import io.github.selii0z.pokelab.incubation.*;
import io.github.selii0z.pokelab.embryo.AnalyzerEntity;
import io.github.selii0z.pokelab.paleontology.FossilStationEntity;
import io.github.selii0z.pokelab.chromatology.ExceptionalChamberEntity;
import net.minecraft.core.*;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.items.IItemHandler;

/** Resource insertion on all cells; existing secured automation retains its configured faces. */
public final class MachineItemPorts {
    private MachineItemPorts(){}
    public static void register(RegisterCapabilitiesEvent event){
        event.registerBlock(Capabilities.ItemHandler.BLOCK,MachineItemPorts::port,
            LabContent.SYNTHESIZER.get(),LabContent.CLEANER.get(),LabContent.PURIFIER.get(),
            LabContent.EXTRACTOR.get(),LabContent.CRYSTALLIZER.get(),LabContent.INCUBATOR.get(),
            LabContent.INCUBATOR_2.get(),LabContent.INCUBATOR_3.get(),LabContent.CRYO.get(),
            LabContent.ANALYZER.get(),LabContent.FOSSIL_STATION.get(),LabContent.EXCEPTIONAL_CHAMBER.get());
    }
    private static BlockEntity resolve(Level level,BlockPos pos){
        if(!(level instanceof net.minecraft.server.level.ServerLevel server)||!server.getServer().isSameThread()||!level.hasChunkAt(pos))return null;
        var state=level.getBlockState(pos);
        if(state.is(LabContent.CRYO.get())&&state.getBlock() instanceof TallMachineBlock tall){
            var main=tall.machinePosition(level,pos,state);
            if(main==null||!level.hasChunkAt(main))return null;
            var be=level.getBlockEntity(main);
            return be instanceof CryoEntity&&!be.isRemoved()?be:null;
        }
        return MachineEnergyPorts.controller(level,pos);
    }
    private static IItemHandler port(Level level,BlockPos pos,BlockState state,BlockEntity ignored,Direction side){
        var owner=resolve(level,pos);if(owner==null)return null;
        IItemHandler target;
        if(owner instanceof ExceptionalChamberEntity chamber)target=chamber.automationItems();
        else if(owner instanceof WorldlyContainer sided){
            if(side==null)return null;
            target=new AutomationPort(owner,sided,side,sided.getContainerSize()-1);
        }else if(owner instanceof Container inventory&&(owner instanceof IncubatorEntity||owner instanceof CryoEntity||owner instanceof AnalyzerEntity||owner instanceof FossilStationEntity)){
            target=new IItemHandler(){
                public int getSlots(){return inventory.getContainerSize();}
                private boolean valid(int i){return i>=0&&i<getSlots();}
                private boolean idle(){return !(owner instanceof AnalyzerEntity a&&a.status()!=0)&&!(owner instanceof FossilStationEntity f&&f.status()!=0);}
                public int getSlotLimit(int i){return !valid(i)?0:owner instanceof IncubatorEntity&&i==1?64:1;}
                public ItemStack getStackInSlot(int i){return valid(i)?inventory.getItem(i).copy():ItemStack.EMPTY;}
                public boolean isItemValid(int i,ItemStack s){return valid(i)&&idle()&&!s.isEmpty()&&inventory.canPlaceItem(i,s);}
                public ItemStack insertItem(int i,ItemStack s,boolean simulate){
                    if(!isItemValid(i,s))return s;var old=inventory.getItem(i);
                    if(!old.isEmpty()&&!ItemStack.isSameItemSameComponents(old,s))return s;
                    int n=Math.min(s.getCount(),Math.max(0,Math.min(getSlotLimit(i),s.getMaxStackSize())-old.getCount()));
                    if(n<=0)return s;
                    if(!simulate)inventory.setItem(i,s.copyWithCount(old.getCount()+n));
                    return n==s.getCount()?ItemStack.EMPTY:s.copyWithCount(s.getCount()-n);
                }
                public ItemStack extractItem(int i,int amount,boolean simulate){return ItemStack.EMPTY;}
            };
        }else return null;
        return new IItemHandler(){
            private boolean live(){return resolve(level,pos)==owner;}
            public int getSlots(){return target.getSlots();}
            public int getSlotLimit(int i){return live()?target.getSlotLimit(i):0;}
            public ItemStack getStackInSlot(int i){return live()?target.getStackInSlot(i):ItemStack.EMPTY;}
            public boolean isItemValid(int i,ItemStack s){return live()&&target.isItemValid(i,s);}
            public ItemStack insertItem(int i,ItemStack s,boolean simulate){return live()?target.insertItem(i,s,simulate):s;}
            public ItemStack extractItem(int i,int amount,boolean simulate){return live()?target.extractItem(i,amount,simulate):ItemStack.EMPTY;}
        };
    }
}
