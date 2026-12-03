package io.github.selii0z.pokelab.energy;
import java.util.*;
/** One-use, session-local confirmation bound to a set of live object identities. */
public final class BulkPlan<T> {
    public static final int FIRST=120,LAST=127,TTL=200;
    private int next=FIRST,ticket,scope;
    private boolean hold;
    private long opened;
    private Set<T> targets=Set.of();
    private static <T> Set<T> identity(Collection<T> values){
        Set<T> set=Collections.newSetFromMap(new IdentityHashMap<>());set.addAll(values);return set;
    }
    public boolean arm(int scope,boolean hold,Collection<T> values,long now){
        if(ticket!=0||next>LAST||values.isEmpty()||values.size()>64||scope<0||scope>ProductionGroups.GROUPS||now<0)return false;
        this.scope=scope;this.hold=hold;opened=now;targets=identity(values);ticket=next++;return true;
    }
    public boolean valid(int scope,Collection<T> values,long now){
        return ticket!=0&&scope==this.scope&&now>=opened&&now-opened<TTL&&targets.equals(identity(values));
    }
    public boolean consume(int id,int scope,Collection<T> values,long now){
        if(ticket==0||id!=ticket)return false;
        boolean ok=valid(scope,values,now);cancel();return ok;
    }
    public int ticket(){return ticket;}
    public boolean hold(){return hold;}
    public int count(){return targets.size();}
    public boolean exhausted(){return next>LAST;}
    public void cancel(){ticket=0;targets=Set.of();}
}
