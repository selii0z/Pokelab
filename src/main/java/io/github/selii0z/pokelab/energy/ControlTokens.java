package io.github.selii0z.pokelab.energy;
import java.util.*;
/** Never reuse a token for a different object within a controller menu session. */
public final class ControlTokens<T> {
    public static final int FIRST=20,LAST=119;
    private final Map<T,Integer> tokens=new IdentityHashMap<>();
    private final Map<Integer,T> targets=new HashMap<>();
    public int token(T target){
        if(target==null)return 0;
        Integer existing=tokens.get(target);if(existing!=null)return existing;
        if(tokens.size()>=LAST-FIRST+1)return 0;
        int id=FIRST+tokens.size();tokens.put(target,id);targets.put(id,target);return id;
    }
    public T target(int id){return targets.get(id);}
}
