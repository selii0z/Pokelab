import io.github.selii0z.pokelab.chromatology.*;
import static io.github.selii0z.pokelab.chromatology.CrystallizationRules.Recipe.*;
public class CrystallizationTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  int flags=0,total=0;
  for(var goal:ChromaticMilestone.values()){
   check(!goal.eligible(goal.target-1,flags));check(goal.eligible(goal.target,flags));flags|=goal.bit();total+=goal.essence();check(!goal.eligible(4096,flags));
  }
  check(total==6);check(total/CRYSTALLIZE.amount==3);
  for(var r:CrystallizationRules.Recipe.values()){
   check(r.ready(r.amount,1,1,true,true));check(!r.ready(r.amount-1,1,1,true,true));
   check(!r.ready(r.amount,0,1,true,true));check(!r.ready(r.amount,1,0,true,true));
   check(!r.ready(r.amount,1,1,false,true));check(!r.ready(r.amount,1,1,true,false));
   check(r.advance(r.ticks-1,false)==r.ticks-1);check(r.advance(r.ticks-1,true)==r.ticks);
   check(r.advance(Integer.MAX_VALUE,true)==r.ticks);check(r.advance(-2,true)==1);
  }
  check(PURIFY.ticks*PURIFY.cost==16000&&CRYSTALLIZE.ticks*CRYSTALLIZE.cost==30000&&STABILIZE.ticks*STABILIZE.cost==48000);
  System.out.println("PASS: "+n+" checks (finite chromatic rewards and resource recipes)");
 }
}
