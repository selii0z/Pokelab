import io.github.selii0z.pokelab.machine.*;
import io.github.selii0z.pokelab.energy.EnergyBuffer;
import io.github.selii0z.pokelab.paleontology.*;
import io.github.selii0z.pokelab.biochemistry.PurificationRules;
import io.github.selii0z.pokelab.genetics.ExtractionRules;
import io.github.selii0z.pokelab.chromatology.CrystallizationRules;
public final class ProductionRecoveryTest {
    private static int checks;
    private static void check(boolean b){if(!b)throw new AssertionError("Check "+(++checks));checks++;}
    private static void cycle(int duration,int cost,java.util.function.IntBinaryOperator advance){
        int total=duration*cost,half=duration/2;
        var energy=new EnergyBuffer(total);
        energy.receive(half*cost,false);
        int p=0;
        for(int i=0;i<half;i++){check(energy.consumeExact(cost));p=advance.applyAsInt(p,1);}
        check(p==half&&energy.stored()==0);
        for(int i=0;i<20;i++){check(!energy.consumeExact(cost));check(advance.applyAsInt(p,0)==p);}
        int restored=CycleRecovery.restore(1,true,p,duration,true,true);check(restored==p);
        energy.receive((duration-half)*cost,false);
        while(restored<duration){check(energy.consumeExact(cost));restored=advance.applyAsInt(restored,1);}
        check(restored==duration&&energy.stored()==0);
        check(CycleRecovery.restore(1,true,restored,duration,true,true)==-1);
        check(CycleRecovery.restore(1,true,p,duration,false,true)==-1);
        check(CycleRecovery.restore(1,true,p,duration,true,false)==-1);
        check(CycleRecovery.restore(0,true,p,duration,true,true)==-1);
        check(CycleRecovery.restore(1,false,p,duration,true,true)==-1);
        check(CycleRecovery.restore(1,true,-1,duration,true,true)==-1);
        check(CycleRecovery.restore(1,true,Integer.MAX_VALUE,duration,true,true)==-1);
        check(CycleRecovery.restore(1,true,0,duration,true,true)==0);
        check(advance.applyAsInt(Integer.MAX_VALUE,1)==duration);
    }
    public static void main(String[] args){
        cycle(CleaningRules.TICKS,CleaningRules.COST,(p,paid)->CleaningRules.advance(p,paid!=0));
        cycle(PurificationRules.TICKS,PurificationRules.COST,(p,paid)->PurificationRules.advance(p,paid!=0));
        for(var r:ExtractionRules.Recipe.values())cycle(r.ticks,r.cost,(p,paid)->r.advance(p,paid!=0));
        for(var r:CrystallizationRules.Recipe.values())cycle(r.ticks,r.cost,(p,paid)->r.advance(p,paid!=0));
        cycle(FossilRules.TICKS,FossilRules.COST,(p,paid)->FossilRules.advance(p,paid!=0));
        check(ProcessingCycle.advance(Integer.MAX_VALUE,true)==ProcessingCycle.DURATION);
        check(ProcessingCycle.advance(199,false)==0);
        check(ProcessingCycle.restore(200)==199);
        check(PurificationRules.ready(1,4,1,true));
        check(!PurificationRules.ready(1,4,1,false));
        check(!PurificationRules.ready(1,3,1,true));
        for(var r:ExtractionRules.Recipe.values()){
            check(r.ready(r.amount,1,1,true,true));check(!r.ready(r.amount-1,1,1,true,true));
            check(!r.ready(r.amount,1,1,false,true));check(!r.ready(r.amount,1,1,true,false));
        }
        for(var r:CrystallizationRules.Recipe.values()){
            check(r.ready(r.amount,1,1,true,true));check(!r.ready(r.amount-1,1,1,true,true));
            check(!r.ready(r.amount,1,1,false,true));check(!r.ready(r.amount,1,1,true,false));
        }
        System.out.println("PASS: "+checks+" checks (processing recovery, energy conservation and recipe guards)");
    }
}
