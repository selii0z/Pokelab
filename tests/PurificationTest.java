import io.github.selii0z.pokelab.biochemistry.PurificationRules;
public class PurificationTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(PurificationRules.ready(1,4,1,true));
  check(!PurificationRules.ready(0,4,1,true));
  check(!PurificationRules.ready(1,3,1,true));
  check(!PurificationRules.ready(1,4,0,true));
  check(!PurificationRules.ready(1,4,1,false));
  check(PurificationRules.advance(299,false)==299);
  check(PurificationRules.advance(299,true)==300);
  check(PurificationRules.advance(Integer.MAX_VALUE,true)==300);
  check(PurificationRules.advance(-4,true)==1);
  check(PurificationRules.TICKS*PurificationRules.COST==12000);
  System.out.println("PASS: "+n+" checks (purification recipe and clock)");
 }
}
