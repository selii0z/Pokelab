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
        check(SwarmRules.waveLimit(0)==10);check(SwarmRules.waveLimit(23)==1);check(SwarmRules.waveLimit(24)==0);
        check(SwarmRules.RADIUS==16&&SwarmRules.WAVE_INTERVAL==600);
        var common=SwarmRules.Kind.COMMON;
        check(SwarmRules.waveLimit(common,0,0)==10);
        check(SwarmRules.waveLimit(common,3,3)==7);
        check(SwarmRules.waveLimit(common,10,10)==2);
        check(SwarmRules.waveLimit(common,10,12)==0);
        check(SwarmRules.waveLimit(common,10,-1)==0);
        check(SwarmRules.waveLimit(common,23,0)==1);
        check(SwarmRules.waveDelay(common,3)==100&&SwarmRules.waveDelay(common,10)==600);
        check(!SwarmRules.eventTag(1,12000).equals(SwarmRules.eventTag(1,24000)));
        for(var kind:SwarmRules.Kind.values())for(int spawned=0;spawned<=kind.budget;spawned++)
            for(int present=0;present<=kind.budget;present++){
                int n=SwarmRules.waveLimit(kind,spawned,present);
                check(n>=0&&spawned+n<=kind.budget&&(n==0||present+n<=SwarmRules.activeCap(kind)));
            }
        check(SwarmRules.expired(100,100));check(!SwarmRules.expired(99,100));
        check(SwarmRules.within(512,0,0,0,512));check(!SwarmRules.within(512,1,0,0,512));
        check(!SwarmRules.within(Integer.MIN_VALUE,0,Integer.MAX_VALUE,0,512));
        check(SwarmRules.distanceBand(129,0,0,0)==128);
        System.out.println("PASS: "+checks+" checks (swarm rules)");
    }
}
