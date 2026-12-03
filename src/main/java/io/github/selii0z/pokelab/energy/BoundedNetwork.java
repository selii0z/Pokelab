package io.github.selii0z.pokelab.energy;
import java.util.*;
import java.util.function.Function;
/** Bounded breadth-first traversal: each node is enqueued once, cycles cannot loop. */
public final class BoundedNetwork {
    private BoundedNetwork(){}
    public static <T> List<T> visit(Iterable<T> seeds,Function<T,? extends Iterable<T>> neighbors,int limit){
        if(limit<=0)return List.of();
        Set<T> seen=new LinkedHashSet<>();ArrayDeque<T> queue=new ArrayDeque<>();
        for(T seed:seeds){if(seen.size()>=limit)break;if(seen.add(seed))queue.add(seed);}
        while(!queue.isEmpty()&&seen.size()<limit){
            T node=queue.remove();
            for(T next:neighbors.apply(node)){
                if(seen.size()>=limit)break;
                if(seen.add(next))queue.add(next);
            }
        }
        return List.copyOf(seen);
    }
}
