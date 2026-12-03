package io.github.selii0z.pokelab.energy;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class BatteryEntity extends BlockEntity {
    public static final int CAPACITY=100000,TRANSFER=160;
    private final LabEnergyStorage energy=new LabEnergyStorage(CAPACITY,TRANSFER,TRANSFER,this::setChanged);
    private final IEnergyStorage input=new Port(true,false),output=new Port(false,true),inspection=new Port(false,false);
    public BatteryEntity(BlockPos pos,BlockState state){super(LabContent.BATTERY_ENTITY.get(),pos,state);}
    public IEnergyStorage port(Direction side){
        if(side==null)return inspection;
        return side==getBlockState().getValue(BatteryBlock.FACING)?output:input;
    }
    private final class Port implements IEnergyStorage {
        private final boolean in,out;
        Port(boolean in,boolean out){this.in=in;this.out=out;}
        public int receiveEnergy(int max,boolean simulate){return in?energy.receiveEnergy(max,simulate):0;}
        public int extractEnergy(int max,boolean simulate){return out?energy.extractEnergy(max,simulate):0;}
        public int getEnergyStored(){return energy.getEnergyStored();}
        public int getMaxEnergyStored(){return CAPACITY;}
        public boolean canExtract(){return out;}
        public boolean canReceive(){return in;}
    }
    public void report(ServerPlayer player){player.sendSystemMessage(Component.translatable("pokelab.battery.status",energy.getEnergyStored(),CAPACITY,Component.translatable("pokelab.direction."+getBlockState().getValue(BatteryBlock.FACING).getName())));}
    public static void tick(Level level,BlockPos pos,BlockState state,BatteryEntity machine){
        if(!level.isClientSide)EnergyNetwork.push(level,pos,new Direction[]{state.getValue(BatteryBlock.FACING)},machine.energy,TRANSFER,false);
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);tag.putInt("energy",energy.getEnergyStored());}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);energy.restore(tag.getInt("energy"));}
}
