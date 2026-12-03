import io.github.selii0z.pokelab.energy.*;
import io.github.selii0z.pokelab.research.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
public final class PerformanceRulesTest {
    private static int n;
    private static void check(boolean b){if(!b)throw new AssertionError("Check "+(n+1));n++;}
    public static void main(String[] args){
        var reads=new AtomicInteger();
        Map<Integer,Boolean> world=new HashMap<>();
        world.put(0,true);world.put(1,true);world.put(2,false);
        var memo=new TraversalMemo<Integer,Boolean>(i->{reads.incrementAndGet();return world.getOrDefault(i,false);});
        for(int i=0;i<1000;i++){check(memo.get(0));check(memo.get(1));check(!memo.get(2));}
        check(reads.get()==3);
        world.put(2,true);
        var fresh=new TraversalMemo<Integer,Boolean>(world::get);
        check(fresh.get(2));check(!memo.get(2));
        for(int specimens=0;specimens<=4;specimens++)for(int habitats=-1;habitats<=6;habitats++)for(boolean owner:new boolean[]{false,true}){
            var study=new SpeciesStudy();
            for(int i=0;i<specimens;i++)study.observe(new UUID(0,i+1),false);
            if(owner)study.observe(null,true);
            var variants=new VariantLog();variants.record("alternate",true);
            check(study.coreComplete(habitats)==(study.percent(habitats,variants)==100));
        }
        var habitat=new HabitatLog();
        for(int i=0;i<12;i++){habitat.record("minecraft:biome_"+i);check(habitat.size()==habitat.entries().size());}
        var network=new TraversalMemo<Integer,Boolean>(i->i>=0&&i<128);
        check(BoundedNetwork.visit(List.of(0),i->List.of(i-1,i+1).stream().filter(network::get).toList(),128).size()==128);
        System.out.println("PASS: "+n+" checks (per-traversal read memo and equivalent study completion)");
    }
}
