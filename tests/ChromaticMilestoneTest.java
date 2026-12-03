import io.github.selii0z.pokelab.chromatology.*;
public class ChromaticMilestoneTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var log=new ChromaticLog();log.record("cobblemon:eevee","@standard");log.record("cobblemon:eevee","alternate");log.record("cobblemon:abra","@standard");
  check(log.species().equals(java.util.List.of("cobblemon:abra","cobblemon:eevee")));
  check(log.forms("cobblemon:eevee").equals(java.util.List.of("@standard","alternate")));
  check(log.formsCount("cobblemon:eevee")==2&&log.formsCount("missing")==0);
  check(log.speciesCount()==2&&log.formCount()==3);
  int flags=0,total=0;
  for(var goal:ChromaticMilestone.values()){
   check(!goal.eligible(goal.target-1,flags));check(goal.eligible(goal.target,flags));flags|=goal.bit();total+=goal.reward;check(!goal.eligible(4096,flags));
  }
  check(total==13500);check(ChromaticMilestone.safeFlags(-1)==15);check(ChromaticMilestone.at(-1)==null&&ChromaticMilestone.at(4)==null);
  System.out.println("PASS: "+n+" checks (chromatic catalogue and milestones)");
 }
}
