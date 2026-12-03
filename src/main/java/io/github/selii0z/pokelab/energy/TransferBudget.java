package io.github.selii0z.pokelab.energy;
/** Shared allowance across capability calls and the battery's own push within one world tick. */
public final class TransferBudget {
    private final int limit;
    private long tick=Long.MIN_VALUE;
    private int used;
    public TransferBudget(int limit){this.limit=Math.max(0,limit);}
    public int remaining(long now){if(tick!=now){tick=now;used=0;}return limit-used;}
    public int offer(long now,int requested){return Math.max(0,Math.min(requested,remaining(now)));}
    public void spend(long now,int amount){int accepted=offer(now,amount);used+=accepted;}
}
