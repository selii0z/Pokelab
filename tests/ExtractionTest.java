import io.github.selii0z.pokelab.genetics.ExtractionRules;
import static io.github.selii0z.pokelab.genetics.ExtractionRules.Recipe.*;
public class ExtractionTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(EXTRACT.ready(2,1,1,true,true));check(!EXTRACT.ready(1,1,1,true,true));
  check(STABILIZE.ready(1,1,1,true,true));
  for(var r:ExtractionRules.Recipe.values()){
   check(!r.ready(2,0,1,true,true));check(!r.ready(2,1,0,true,true));
   check(!r.ready(2,1,1,false,true));check(!r.ready(2,1,1,true,false));
   check(r.advance(r.ticks-1,false)==r.ticks-1);
   check(r.advance(r.ticks-1,true)==r.ticks);
   check(r.advance(Integer.MAX_VALUE,true)==r.ticks);
   check(r.advance(-5,true)==1);
  }
  check(EXTRACT.ticks*EXTRACT.cost==18000);check(STABILIZE.ticks*STABILIZE.cost==16000);
  check(EXTRACT.required(0)==2&&STABILIZE.required(0)==1&&STABILIZE.required(3)==0);
  System.out.println("PASS: "+n+" checks (genetic resource recipes)");
 }
}
