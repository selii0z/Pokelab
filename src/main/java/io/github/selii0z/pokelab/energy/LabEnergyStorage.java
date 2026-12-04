package io.github.selii0z.pokelab.energy;
import net.neoforged.neoforge.energy.IEnergyStorage;
/** Stable capability wrapper; only the owning block entity can generate or spend internal FE. */
public final class LabEnergyStorage implements IEnergyStorage {
    private final EnergyBuffer buffer;
    private final int receiveLimit,extractLimit;
    private final Runnable dirty;
    private final TransferBudget inbound;
    TransferBudget inbound(){return inbound;}
    private long generated,consumed;
    public long generated(){return generated;}
    public long consumed(){return consumed;}
    public LabEnergyStorage(int capacity,int receiveLimit,int extractLimit,Runnable dirty){
        this.buffer=new EnergyBuffer(capacity);this.receiveLimit=receiveLimit;this.inbound=new TransferBudget(receiveLimit);this.extractLimit=extractLimit;this.dirty=dirty;
    }
    @Override public int receiveEnergy(int amount,boolean simulate){
        int n=buffer.receive(Math.min(amount,receiveLimit),simulate);if(n>0&&!simulate)dirty.run();return n;
    }
    @Override public int extractEnergy(int amount,boolean simulate){
        int n=buffer.extract(Math.min(amount,extractLimit),simulate);if(n>0&&!simulate)dirty.run();return n;
    }
    @Override public int getEnergyStored(){return buffer.stored();}
    @Override public int getMaxEnergyStored(){return buffer.capacity();}
    @Override public boolean canExtract(){return extractLimit>0;}
    @Override public boolean canReceive(){return receiveLimit>0;}
    public void restore(int value){buffer.restore(value);}
    public int generate(int amount){int n=buffer.receive(amount,false);if(n>0){generated=MonitorMath.add(generated,n);dirty.run();}return n;}
    public boolean consume(int amount){if(!buffer.consumeExact(amount))return false;if(amount>0){consumed=MonitorMath.add(consumed,amount);dirty.run();}return true;}
}
