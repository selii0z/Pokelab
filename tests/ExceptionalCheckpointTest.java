import io.github.selii0z.pokelab.chromatology.*;
import io.github.selii0z.pokelab.chromatology.ExceptionalCycle.*;
import io.github.selii0z.pokelab.chromatology.ExceptionalCheckpoint.Saved;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class ExceptionalCheckpointTest {
    private static void check(boolean b,String label){if(!b)throw new AssertionError(label);}
    public static void main(String[] args) {
        var recipe=ExceptionalCrystallizationRules.recipes(120,120,120).get(2);
        var live=new ArrayList<Stack>();
        for(var i:recipe.ingredients()){
            if(i.item().equals(ExceptionalCrystallizationRules.SHARD)){
                for(int j=0;j<i.count();j++)live.add(new Stack(i.item(),"native-"+j,1));
            }else live.add(new Stack(i.item(),"native",i.count()));
        }
        live.add(Stack.EMPTY);
        Gate ok=new Gate(true,true,true,true,true);
        Predicate<String> registered=id->true;
        Predicate<Stack> eligible=s->true;
        var start=ExceptionalCycle.start(recipe,live,ok,registered,eligible).orElseThrow();
        var later=new Snapshot(start.schema(),recipe,start.inputs(),start.debits(),100000);
        var saved=ExceptionalCheckpoint.capture(later);
        check(ExceptionalCheckpoint.resume(saved,recipe,live,ok,registered,eligible).orElseThrow().equals(later),"long restart");
        check(ExceptionalCheckpoint.capture(later).equals(saved),"deterministic");
        var changed=new ArrayList<>(live);
        var s=changed.get(2);changed.set(2,new Stack(s.item(),"changed",s.count()));
        check(ExceptionalCheckpoint.resume(saved,recipe,changed,ok,registered,eligible).isEmpty(),"changed components");
        changed=new ArrayList<>(live);changed.set(2,Stack.EMPTY);
        check(ExceptionalCheckpoint.resume(saved,recipe,changed,ok,registered,eligible).isEmpty(),"missing input");
        var swapped=new ArrayList<>(live);java.util.Collections.swap(swapped,2,3);
        check(ExceptionalCheckpoint.resume(saved,recipe,swapped,ok,registered,eligible).isEmpty(),"slot order");
        check(ExceptionalCheckpoint.resume(saved,ExceptionalCrystallizationRules.recipes(120,120,121).get(2),live,ok,registered,eligible).isEmpty(),"recipe change");
        check(ExceptionalCheckpoint.resume(new Saved(2,saved.recipeId(),saved.progress(),saved.digest()),recipe,live,ok,registered,eligible).isEmpty(),"schema");
        check(ExceptionalCheckpoint.resume(new Saved(1,saved.recipeId(),saved.progress()+1,saved.digest()),recipe,live,ok,registered,eligible).isEmpty(),"modified progress");
        check(ExceptionalCheckpoint.resume(new Saved(1,saved.recipeId(),-1,saved.digest()),recipe,live,ok,registered,eligible).isEmpty(),"negative");
        check(ExceptionalCheckpoint.resume(new Saved(1,saved.recipeId(),recipe.durationTicks()+1,saved.digest()),recipe,live,ok,registered,eligible).isEmpty(),"out of range");
        check(ExceptionalCheckpoint.resume(new Saved(1,saved.recipeId(),saved.progress(),"bad"),recipe,live,ok,registered,eligible).isEmpty(),"bad digest");
        check(ExceptionalCheckpoint.resume(saved,recipe,live,new Gate(true,true,true,false,true),registered,eligible).isEmpty(),"dependency gate");
        check(ExceptionalCheckpoint.resume(saved,recipe,live,ok,id->!id.equals(recipe.output()),eligible).isEmpty(),"missing native output");
        var ready=new Snapshot(start.schema(),recipe,start.inputs(),start.debits(),recipe.durationTicks());
        var recovered=ExceptionalCheckpoint.resume(ExceptionalCheckpoint.capture(ready),recipe,live,ok,registered,eligible).orElseThrow();
        check(ExceptionalCycle.step(recovered,recipe,live,ok,registered,eligible,0).energyCost()==0,"ready restart no extra cost");
        var completion=ExceptionalCycle.completion(recovered,recipe,live,ok,registered,eligible).orElseThrow();
        check(ExceptionalCheckpoint.resume(ExceptionalCheckpoint.capture(ready),recipe,completion.remaining(),ok,registered,eligible).isEmpty(),"stale checkpoint after debit");
        System.out.println("PASS: exceptional checkpoint reconstruction and invalid data guards");
    }
}
