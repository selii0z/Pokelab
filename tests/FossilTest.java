import io.github.selii0z.pokelab.paleontology.FossilRules;
import java.util.*;
public class FossilTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(FossilRules.advance(0,false)==0);
  check(FossilRules.advance(99,true)==100);
  check(FossilRules.advance(100,true)==100);
  check(FossilRules.advance(-4,true)==1);
  check(FossilRules.TICKS*FossilRules.COST==2000);
  var set=new HashSet<String>();
  check(FossilRules.record(set,"cobblemon:omanyte"));
  check(!FossilRules.record(set,"cobblemon:omanyte"));
  check(!FossilRules.record(set,"not an id"));
  check(!FossilRules.record(set,"a:"+"x".repeat(100)));
  for(int i=0;i<4096;i++)FossilRules.record(set,"test:fossil"+i);
  check(set.size()==4096);check(!FossilRules.record(set,"test:extra"));
  System.out.println("PASS: "+n+" checks (fossil analysis rules)");
 }
}
