import io.github.selii0z.pokelab.ecology.SwarmRules;
public class SwarmTest {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("Check "+checks);}
    public static void main(String[] args){
        check(SwarmRules.species("minecraft:plains",false,false).contains("mareep"));
        check(SwarmRules.species("minecraft:plains",true,false).contains("wooper"));
        check(SwarmRules.species("minecraft:forest",false,true).contains("spinarak"));
        check(SwarmRules.species("minecraft:desert",false,false).isEmpty());
        check(SwarmRules.validSpecies("mareep"));check(!SwarmRules.validSpecies("mewtwo"));
        check(SwarmRules.waveLimit(0)==3);check(SwarmRules.waveLimit(23)==1);check(SwarmRules.waveLimit(24)==0);
        check(SwarmRules.expired(100,100));check(!SwarmRules.expired(99,100));
        check(SwarmRules.within(512,0,0,0,512));check(!SwarmRules.within(512,1,0,0,512));
        check(!SwarmRules.within(Integer.MIN_VALUE,0,Integer.MAX_VALUE,0,512));
        check(SwarmRules.distanceBand(129,0,0,0)==128);
        System.out.println("PASS: "+checks+" checks (swarm rules)");
    }
}
