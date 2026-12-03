package io.github.selii0z.pokelab.security;
import java.util.*;
/** Button IDs bind an explicit grant/revoke action to a UUID, never a row number. */
public final class MemberActions {
    public static final int FIRST=20,LAST=127;
    public record Action(UUID player,boolean grant){}
    private final Map<Action,Integer> ids=new HashMap<>();
    private final Map<Integer,Action> actions=new HashMap<>();
    private int next=FIRST;
    public int token(Action action){
        if(action==null||action.player()==null)return 0;
        Integer old=ids.get(action);if(old!=null)return old;
        if(next>LAST)return 0;int id=next++;ids.put(action,id);actions.put(id,action);return id;
    }
    public Action get(int token){return actions.get(token);}
    public Action consume(int token){Action a=actions.remove(token);if(a!=null)ids.remove(a);return a;}
    public void retain(Collection<Action> visible){Set<Action> keep=new HashSet<>(visible);for(Action a:new ArrayList<>(ids.keySet()))if(!keep.contains(a)){actions.remove(ids.remove(a));}}
    public boolean exhausted(){return next>LAST;}
    public static boolean allowed(UUID owner,UUID target,boolean trusted,boolean online,boolean grant,int count){
        return owner!=null&&target!=null&&!owner.equals(target)&&(grant?!trusted&&online&&count<32:trusted);
    }
}
