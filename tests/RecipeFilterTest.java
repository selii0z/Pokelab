import io.github.selii0z.pokelab.automation.RecipeFilter;
public class RecipeFilterTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(RecipeFilter.restore(-1,3)==0);check(RecipeFilter.restore(4,3)==0);
  check(RecipeFilter.next(0,3)==1);check(RecipeFilter.next(3,3)==0);
  check(RecipeFilter.allows(0,1));check(RecipeFilter.allows(0,3));check(!RecipeFilter.allows(0,0));
  check(RecipeFilter.allows(2,2));check(!RecipeFilter.allows(2,1));check(!RecipeFilter.allows(2,3));
  System.out.println("PASS: "+n+" checks (recipe filter)");
 }
}
