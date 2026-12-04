import io.github.selii0z.pokelab.chromatology.*;
import io.github.selii0z.pokelab.chromatology.ExceptionalCycle.*;
import java.util.ArrayList;
import java.util.HashMap;
import static io.github.selii0z.pokelab.chromatology.ExceptionalCrystallizationRules.*;

/** Integration of the pure catalogue, checkpoints and component guards; not a game test. */
public final class ExceptionalChainTest {
    static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
    public static void main(String[] args){
        var recipes=ExceptionalRecipeGuide.PREVIEW;
        Gate ok=new Gate(true,true,true,true,true);
        var stock=new HashMap<String,Integer>();
        long total=0;
        for(var r:recipes){
            var slots=new ArrayList<Stack>();
            for(var i:r.ingredients()){
                if(i.item().equals(CRYSTAL)||i.item().equals(CORE)){
                    check(stock.getOrDefault(i.item(),0)>=i.count(),"previous native output");
                    stock.merge(i.item(),-i.count(),Integer::sum);
                }
                int limit=i.item().equals(SHARD)?1:64;
                for(int left=i.count();left>0;){
                    int n=Math.min(left,limit);slots.add(new Stack(i.item(),"native",n));left-=n;
                }
            }
            slots.add(new Stack(SHARD,"charged",1));
            while(slots.size()<108)slots.add(Stack.EMPTY);
            check(slots.size()==108,"fits two pages");
            var eligible=(java.util.function.Predicate<Stack>)s->!s.components().equals("charged");
            var started=ExceptionalCycle.start(r,slots,ok,id->true,eligible).orElseThrow();
            check(ExceptionalCycle.step(started,r,slots,ok,id->true,eligible,59).energyCost()==0,"no energy");
            var halfway=new Snapshot(started.schema(),r,started.inputs(),started.debits(),r.durationTicks()/2);
            var saved=ExceptionalCheckpoint.capture(halfway);
            check(ExceptionalCheckpoint.resume(saved,r,slots,ok,id->true,eligible).orElseThrow().equals(halfway),"restart");
            check(ExceptionalCheckpoint.resume(saved,r,slots,new Gate(true,false,true,true,true),id->true,eligible).isEmpty(),"disabled on restart");
            var near=new Snapshot(started.schema(),r,started.inputs(),started.debits(),r.durationTicks()-1);
            var last=ExceptionalCycle.step(near,r,slots,ok,id->true,eligible,60);
            check(last.energyCost()==60&&last.status()==Status.READY,"last tick");
            var done=ExceptionalCycle.completion(last.snapshot(),r,slots,ok,id->true,eligible).orElseThrow();
            check(done.count()==1&&done.remaining().stream().mapToInt(Stack::count).sum()==1,"only charged shard survives");
            check(done.remaining().stream().anyMatch(s->s.components().equals("charged")),"charged protected");
            check(ExceptionalCycle.completion(last.snapshot(),r,done.remaining(),ok,id->true,eligible).isEmpty(),"cannot reuse old snapshot");
            stock.merge(done.output(),1,Integer::sum);
            total+=r.totalEnergy();
        }
        check(stock.get(CRYSTAL)==0&&stock.get(CORE)==0&&stock.get(RAID)==1,"one native raid crystal");
        check(total==25_920_000L,"six hours energy total");
        System.out.println("PASS: three-recipe chain, charged shard, checkpoints and exact planned outputs");
    }
}
