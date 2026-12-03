package io.github.selii0z.pokelab.energy;
/** Server-owned bounded buffer. Simulation never changes state. */
public final class EnergyBuffer {
    private final int capacity;
    private int stored;
    public EnergyBuffer(int capacity){if(capacity<=0)throw new IllegalArgumentException();this.capacity=capacity;}
    public int capacity(){return capacity;}
    public int stored(){return stored;}
    public void restore(int value){stored=Math.max(0,Math.min(capacity,value));}
    public int receive(int amount,boolean simulate){int n=Math.min(Math.max(0,amount),capacity-stored);if(!simulate)stored+=n;return n;}
    public int extract(int amount,boolean simulate){int n=Math.min(Math.max(0,amount),stored);if(!simulate)stored-=n;return n;}
    public boolean consumeExact(int amount){if(amount<0||stored<amount)return false;stored-=amount;return true;}
}
