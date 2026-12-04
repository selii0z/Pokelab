package io.github.selii0z.pokelab.energy;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.minecraft.world.item.ItemStack;

public final class GeneratorResourcePorts {
    private GeneratorResourcePorts(){}
    public static void register(RegisterCapabilitiesEvent event){
        event.registerBlock(Capabilities.ItemHandler.BLOCK,GeneratorResourcePorts::items,LabContent.GENERATOR.get());
        event.registerBlock(Capabilities.FluidHandler.BLOCK,GeneratorResourcePorts::fluids,LabContent.GENERATOR.get());
    }
    private static GeneratorEntity resolve(Level level,BlockPos pos){
        if(!(level instanceof net.minecraft.server.level.ServerLevel server)||!server.getServer().isSameThread()||!level.hasChunkAt(pos))return null;
        var state=level.getBlockState(pos);
        if(!(state.getBlock() instanceof GeneratorBlock block))return null;
        var main=block.machinePosition(level,pos,state);
        return main!=null&&level.hasChunkAt(main)&&level.getBlockEntity(main) instanceof GeneratorEntity e&&!e.isRemoved()?e:null;
    }
    private static IItemHandler items(Level level,BlockPos pos,BlockState state,BlockEntity ignored,Direction side){
        var owner=resolve(level,pos);if(owner==null)return null;
        return new IItemHandler(){
            private boolean live(){return resolve(level,pos)==owner;}
            public int getSlots(){return GeneratorRules.SLOTS+1;}
            private boolean valid(int i){return i>=0&&i<getSlots();}
            public ItemStack getStackInSlot(int i){return live()&&valid(i)?owner.getItem(i).copy():ItemStack.EMPTY;}
            public int getSlotLimit(int i){return valid(i)?64:0;}
            public boolean isItemValid(int i,ItemStack s){return live()&&i>=0&&i<GeneratorRules.SLOTS&&GeneratorEntity.accepts(s);}
            public ItemStack insertItem(int i,ItemStack s,boolean simulate){
                if(!isItemValid(i,s))return s;var old=owner.getItem(i);
                if(!old.isEmpty()&&!ItemStack.isSameItemSameComponents(old,s))return s;
                int n=Math.min(s.getCount(),Math.max(0,s.getMaxStackSize()-old.getCount()));
                if(n<=0)return s;
                if(!simulate)owner.setItem(i,s.copyWithCount(old.getCount()+n));
                return n==s.getCount()?ItemStack.EMPTY:s.copyWithCount(s.getCount()-n);
            }
            public ItemStack extractItem(int i,int amount,boolean simulate){
                if(!live()||i!=GeneratorRules.RETURN_SLOT||amount<=0)return ItemStack.EMPTY;
                return simulate?owner.getItem(i).copyWithCount(Math.min(amount,owner.getItem(i).getCount())):owner.removeItem(i,amount);
            }
        };
    }
    private static IFluidHandler fluids(Level level,BlockPos pos,BlockState state,BlockEntity ignored,Direction side){
        var owner=resolve(level,pos);if(owner==null)return null;
        return new IFluidHandler(){
            private boolean live(){return resolve(level,pos)==owner;}
            public int getTanks(){return 1;}
            public FluidStack getFluidInTank(int i){return i==0&&live()&&owner.lava()>0?new FluidStack(Fluids.LAVA,owner.lava()):FluidStack.EMPTY;}
            public int getTankCapacity(int i){return i==0?GeneratorRules.TANK:0;}
            public boolean isFluidValid(int i,FluidStack s){return i==0&&s.getFluid()==Fluids.LAVA;}
            public int fill(FluidStack s,FluidAction action){return live()&&isFluidValid(0,s)?owner.fillLava(s.getAmount(),action.simulate()):0;}
            public FluidStack drain(FluidStack s,FluidAction action){return FluidStack.EMPTY;}
            public FluidStack drain(int amount,FluidAction action){return FluidStack.EMPTY;}
        };
    }
}
