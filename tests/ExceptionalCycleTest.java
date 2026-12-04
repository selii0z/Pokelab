import io.github.selii0z.pokelab.chromatology.ExceptionalCycle;
import io.github.selii0z.pokelab.chromatology.ExceptionalCycle.*;
import io.github.selii0z.pokelab.chromatology.ExceptionalCrystallizationRules;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class ExceptionalCycleTest {
    private static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
    public static void main(String[] args){
        var raid=ExceptionalCrystallizationRules.recipes(120,120,120).get(2);
        var input=new ArrayList<Stack>();
        for(var i:raid.ingredients()){
            if(i.item().equals(ExceptionalCrystallizationRules.SHARD)){
                for(int j=0;j<i.count();j++)input.add(new Stack(i.item(),"fragment-"+j,1));
            }else input.add(new Stack(i.item(),"native",i.count()+ (i.count()>1?1:0)));
        }
        input.add(Stack.EMPTY);
        Gate ok=new Gate(true,true,true,true,true);
        Predicate<String> registry=id->true;
        Predicate<Stack> eligible=s->true;
        check(input.size()==13,"12 inputs plus empty slot");
        check(ExceptionalCycle.start(raid,input,new Gate(true,false,true,true,true),registry,eligible).isEmpty(),"balance");
        check(ExceptionalCycle.start(raid,input,new Gate(true,true,true,false,true),registry,eligible).isEmpty(),"native placement");
        check(ExceptionalCycle.start(raid,input,ok,registry,s->!s.components().equals("fragment-0")).isEmpty(),"ineligible component");
        check(ExceptionalCycle.start(raid,input,ok,id->!id.equals(raid.output()),eligible).isEmpty(),"missing output");
        var start=ExceptionalCycle.start(raid,input,ok,registry,eligible).orElseThrow();
        check(start.debits().size()==12,"distributed nonstackable ingredients");
        check(ExceptionalCycle.completion(start,raid,input,ok,registry,eligible).isEmpty(),"premature completion");
        var paused=ExceptionalCycle.step(start,raid,input,ok,registry,eligible,59);
        check(paused.status()==Status.NO_POWER&&paused.snapshot().equals(start)&&paused.energyCost()==0,"no energy");
        var changed=new ArrayList<>(input);
        var old=changed.get(2);changed.set(2,new Stack(old.item(),"changed",old.count()));
        check(ExceptionalCycle.restore(start,raid,changed,ok,registry,eligible).isEmpty(),"component fingerprint");
        var corrupt=new Snapshot(1,raid,start.inputs(),List.of(new Debit(0,999)),0);
        check(ExceptionalCycle.restore(corrupt,raid,input,ok,registry,eligible).isEmpty(),"corrupt allocation");
        var occupied=new Gate(true,true,true,true,false);
        check(ExceptionalCycle.step(start,raid,input,occupied,registry,eligible,60).status()==Status.BLOCKED,"occupied output");
        var near=new Snapshot(1,raid,start.inputs(),start.debits(),raid.durationTicks()-1);
        check(ExceptionalCycle.restore(near,raid,input,ok,registry,eligible).isPresent(),"resume long cycle");
        check(ExceptionalCycle.restore(near,ExceptionalCrystallizationRules.recipes(120,120,121).get(2),input,ok,registry,eligible).isEmpty(),"changed approved recipe");
        var last=ExceptionalCycle.step(near,raid,input,ok,registry,eligible,60);
        check(last.status()==Status.READY&&last.energyCost()==60,"last paid tick");
        check(ExceptionalCycle.step(last.snapshot(),raid,input,ok,registry,eligible,60).energyCost()==0,"no additional FE after ready");
        var result=ExceptionalCycle.completion(last.snapshot(),raid,input,ok,registry,eligible).orElseThrow();
        check(result.output().equals(raid.output())&&result.count()==1,"native result");
        check(result.remaining().stream().mapToInt(Stack::count).sum()==2,"only required quantities");
        check(input.get(0).count()==1&&input.get(2).count()==1,"pure engine does not mutate live inputs");
        check(ExceptionalCycle.completion(last.snapshot(),raid,result.remaining(),ok,registry,eligible).isEmpty(),"old snapshot cannot debit changed inventory");
        for(int n:new int[]{0,32767,32768,65535,65536,144000,1728000,Integer.MAX_VALUE}){
            check(ExceptionalCycle.fromWords((short)ExceptionalCycle.lowWord(n),(short)ExceptionalCycle.highWord(n))==n,"long progress transport");
        }
        System.out.println("PASS: exceptional cycle allocation, guards, recovery, cost proposals and split-word synchronization");
    }
}
