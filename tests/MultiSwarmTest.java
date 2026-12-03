import io.github.selii0z.pokelab.ecology.SwarmRules;
public class MultiSwarmTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(SwarmRules.MAX_ACTIVE==4);
  check(SwarmRules.MAX_ACTIVE*SwarmRules.BUDGET==96);
  check(SwarmRules.START_INTERVAL<SwarmRules.DURATION);
  check(!SwarmRules.separated(0,0,191,0));
  check(SwarmRules.separated(0,0,192,0));
  check(SwarmRules.nextId(32767)==1);
  check(SwarmRules.nextId(0)==1);
  check(SwarmRules.nextId(1)==2);
  System.out.println("PASS: "+n+" checks (multi-swarm rules)");
 }
}
