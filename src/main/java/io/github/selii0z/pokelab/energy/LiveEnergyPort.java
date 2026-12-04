package io.github.selii0z.pokelab.energy;
import java.util.function.BooleanSupplier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** External FE access is valid only while the original block entity remains loaded. */
public final class LiveEnergyPort implements IEnergyStorage {
    private final BlockEntity owner;
    private final LabEnergyStorage storage;
    private final BooleanSupplier receive,extract;
    private final TransferBudget inbound,outbound;
    public LiveEnergyPort(BlockEntity owner,LabEnergyStorage storage){
        this(owner,storage,()->true,()->true,storage.inbound(),null);
    }
    public LiveEnergyPort(BlockEntity owner,LabEnergyStorage storage,BooleanSupplier receive,BooleanSupplier extract,TransferBudget inbound,TransferBudget outbound){
        this.owner=owner;this.storage=storage;this.receive=receive;this.extract=extract;this.inbound=inbound;this.outbound=outbound;
    }
    LabEnergyStorage telemetry(){return storage;}
    private boolean live(){
        var level=owner.getLevel();
        return level instanceof net.minecraft.server.level.ServerLevel server&&server.getServer().isSameThread()&&!owner.isRemoved()&&level.hasChunkAt(owner.getBlockPos())&&level.getBlockEntity(owner.getBlockPos())==owner;
    }
    @Override public boolean canReceive(){return live()&&receive.getAsBoolean()&&storage.canReceive();}
    @Override public boolean canExtract(){return live()&&extract.getAsBoolean()&&storage.canExtract();}
    @Override public int getEnergyStored(){return live()?storage.getEnergyStored():0;}
    @Override public int getMaxEnergyStored(){return storage.getMaxEnergyStored();}
    @Override public int receiveEnergy(int amount,boolean simulate){
        if(amount<=0||!canReceive())return 0;
        long tick=owner.getLevel().getGameTime();
        int n=storage.receiveEnergy(inbound==null?amount:inbound.offer(tick,amount),simulate);
        if(!simulate&&inbound!=null)inbound.spend(tick,n);
        return n;
    }
    @Override public int extractEnergy(int amount,boolean simulate){
        if(amount<=0||!canExtract())return 0;
        long tick=owner.getLevel().getGameTime();
        int n=storage.extractEnergy(outbound==null?amount:outbound.offer(tick,amount),simulate);
        if(!simulate&&outbound!=null)outbound.spend(tick,n);
        return n;
    }
}
