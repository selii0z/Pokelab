package io.github.selii0z.pokelab.chromatology;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** Pure bounded transfer planner. Caller must check real item/component equality and permissions. */
public final class ExceptionalTransfer {
    private ExceptionalTransfer(){}
    public record Target(int slot,int capacity,boolean empty){
        public Target{if(slot<0||capacity<0)throw new IllegalArgumentException();}
    }
    public record Move(int slot,int count){}
    public record Plan(List<Move> moves,int moved){
        public Plan{moves=List.copyOf(moves);}
    }
    public static Plan plan(int requested,List<Target> targets){
        if(requested<=0)return new Plan(List.of(),0);
        var seen=new HashSet<Integer>();
        for(var target:targets)if(!seen.add(target.slot()))throw new IllegalArgumentException("Duplicate slot");
        var moves=new ArrayList<Move>();
        int remaining=requested;
        // First merge compatible stacks, then use empty slots, retaining deterministic slot order.
        for(boolean empty:new boolean[]{false,true}){
            for(var target:targets){
                if(remaining==0)break;
                if(target.empty()!=empty||target.capacity()==0)continue;
                int amount=Math.min(remaining,target.capacity());
                moves.add(new Move(target.slot(),amount));remaining-=amount;
            }
        }
        return new Plan(moves,requested-remaining);
    }
}
