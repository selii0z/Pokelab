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
    private final BatteryTier tier;
    private final LabEnergyStorage energy;
    private final TransferBudget inbound,outbound;
    private final java.util.EnumMap<Direction,IEnergyStorage> ports=new java.util.EnumMap<>(Direction.class);
    private final IEnergyStorage inspection;
    public BatteryEntity(BlockPos pos,BlockState state){super(LabContent.BATTERY_ENTITY.get(),pos,state);
        tier=state.is(LabContent.BATTERY_3.get())?BatteryTier.INDUSTRIAL:state.is(LabContent.BATTERY_2.get())?BatteryTier.ADVANCED:BatteryTier.BASIC;
        energy=new LabEnergyStorage(tier.capacity,tier.transfer,tier.transfer,this::setChanged);
        inbound=new TransferBudget(tier.transfer);outbound=new TransferBudget(tier.transfer);
        inspection=new LiveEnergyPort(this,energy,()->false,()->false,null,null);
        for(Direction side:Direction.values())ports.put(side,new LiveEnergyPort(this,energy,()->side!=getBlockState().getValue(BatteryBlock.FACING),()->side==getBlockState().getValue(BatteryBlock.FACING),inbound,outbound));
    }
    LabEnergyStorage telemetry(){return energy;}
    public IEnergyStorage port(Direction side){
        return side==null?inspection:ports.get(side);
    }
    public void report(ServerPlayer player){player.sendSystemMessage(Component.translatable("pokelab.battery.status",energy.getEnergyStored(),tier.capacity,Component.translatable("pokelab.direction."+getBlockState().getValue(BatteryBlock.FACING).getName())));player.sendSystemMessage(Component.translatable("pokelab.battery.transfer",tier.transfer));}
    public static void tick(Level level,BlockPos pos,BlockState state,BatteryEntity machine){
        if(level.isClientSide)return;
        long now=level.getGameTime();
        int moved=EnergyNetwork.push(level,pos,new Direction[]{state.getValue(BatteryBlock.FACING)},machine.energy,machine.outbound.remaining(now),false);
        machine.outbound.spend(now,moved);
        // Stagger the inexpensive visual update; do not notify neighboring networks.
        if(Math.floorMod(now+pos.asLong(),20)==0){
            BlockState current=level.getBlockState(pos);
            if(current.is(state.getBlock())&&level.getBlockEntity(pos)==machine){
                int band=ChargeDisplay.band(machine.energy.getEnergyStored(),machine.tier.capacity);
                if(current.getValue(BatteryBlock.CHARGE)!=band)
                    level.setBlock(pos,current.setValue(BatteryBlock.CHARGE,band),net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
            }
        }
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);tag.putInt("energy",energy.getEnergyStored());}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);energy.restore(tag.getInt("energy"));}
}
