import io.github.selii0z.pokelab.ecology.SwarmRules;
import static io.github.selii0z.pokelab.ecology.SwarmRewards.*;
public class SwarmRewardsTest{
    static void check(boolean value){if(!value)throw new AssertionError();}
    public static void main(String[] args){
        for(var kind:SwarmRules.Kind.values()){
            int hits=0;
            for(int i=0;i<100;i++){
                int ivs=perfectIvs(kind,i);
                if(ivs>0){hits++;check(ivs==(kind==SwarmRules.Kind.EXCEPTIONAL?5:4));}
            }
            check(hits==switch(kind){case COMMON->5;case EXCEPTIONAL->10;default->8;});
        }
        check(properties(SwarmRules.Kind.COMMON,99,99,99,false).isEmpty());
        check(properties(SwarmRules.Kind.EXCEPTIONAL,0,0,0,true).equals(" min_perfect_ivs=5 hiddenability=true scale_modifier=1.25"));
        check(properties(SwarmRules.Kind.COMMON,5,4,4,false).equals(" hiddenability=true scale_modifier=0.80"));
        check(extraShinyChance(Double.NaN)==0&&extraShinyChance(0)==0&&extraShinyChance(1)==0);
        for(double r:new double[]{2,3,100,8192}){
            double p=1/r;check(Math.abs(p+(1-p)*extraShinyChance(r)-Math.min(1,2*p))<1e-12);
        }
        System.out.println("PASS: independent outbreak reward rates, native property strings and conditional shiny bonus");
    }
}
