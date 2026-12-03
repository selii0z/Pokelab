package io.github.selii0z.pokelab.research;
import java.util.*;
public final class ResearchProfile {
    public static final long MAX = 1_000_000_000L;
    private long xp, points;
    private final EnumSet<Technology> unlocked = EnumSet.of(Technology.FOUNDATIONS);
    public ResearchProfile() {}
    public ResearchProfile(long xp,long points,Collection<Technology> known) {
        if(xp<0 || xp>MAX || points<0 || points>xp) throw new IllegalArgumentException("Invalid research balances");
        this.xp=xp;this.points=points;
        // Reconstruct only technologies whose prerequisites were also saved.
        for(Technology t:Technology.values()) if(known.contains(t) && unlocked.containsAll(t.prerequisites)) unlocked.add(t);
    }
    /** Salvage numeric balances without awarding new research or resetting claim history. */
    public static ResearchProfile restore(long xp,long points,Collection<Technology> known){
        long safeXp=Math.max(0,Math.min(MAX,xp));
        long safePoints=Math.max(0,Math.min(safeXp,points));
        return new ResearchProfile(safeXp,safePoints,known);
    }
    public long xp(){return xp;}
    public long points(){return points;}
    public Set<Technology> unlocked(){return Set.copyOf(unlocked);}
    public int level(){return Math.min(100,1+(int)Math.sqrt(xp/25.0));}
    public void award(long amount){
        if(amount<=0 || amount>MAX) throw new IllegalArgumentException("Invalid reward");
        long accepted=Math.min(amount,MAX-xp);xp+=accepted;points+=accepted;
    }
    public enum Result { UNLOCKED, ALREADY_UNLOCKED, MISSING_PREREQUISITES, INSUFFICIENT_XP, INSUFFICIENT_POINTS }
    public Result unlock(Technology t){
        Objects.requireNonNull(t);
        if(unlocked.contains(t))return Result.ALREADY_UNLOCKED;
        if(!unlocked.containsAll(t.prerequisites))return Result.MISSING_PREREQUISITES;
        if(xp<t.minXp)return Result.INSUFFICIENT_XP;
        if(points<t.cost)return Result.INSUFFICIENT_POINTS;
        points-=t.cost;unlocked.add(t);return Result.UNLOCKED;
    }
}
