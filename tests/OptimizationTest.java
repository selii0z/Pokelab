import io.github.selii0z.pokelab.genetics.OptimizationRules;
public class OptimizationTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(OptimizationRules.canApply(0,30,2));
  check(OptimizationRules.next(30)==31);
  check(!OptimizationRules.canApply(0,31,0));
  check(!OptimizationRules.canApply(0,20,3));
  check(!OptimizationRules.canApply(-1,20,0));
  check(!OptimizationRules.canApply(6,20,0));
  check(!OptimizationRules.canApply(0,-1,0));
  check(OptimizationRules.used(2,1)==2);
  check(OptimizationRules.used(1,3)==3);
  check(OptimizationRules.used(99,-1)==3);
  check(OptimizationRules.next(31)==31);
  System.out.println("PASS: "+n+" checks (genetic limits)");
 }
}
