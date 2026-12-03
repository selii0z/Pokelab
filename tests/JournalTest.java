import io.github.selii0z.pokelab.research.*;
public class JournalTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var o=Observation.unknown();
  check(o.count()==0);check(o.record(0,1).count()==0);
  o=o.record(12,40).record(5,50).record(19,60);
  check(o.count()==3&&o.minimum()==5&&o.maximum()==19&&o.first()==40&&o.last()==60);
  check(Observation.restore(3,19,5,0,1).count()==0);
  check(Observation.restore(3,5,19,100,1).count()==0);
  check(Observation.restore(Integer.MAX_VALUE,5,19,1,2).record(20,3).count()==Observation.MAX_COUNT);
  check(JournalRules.pages(0)==1&&JournalRules.pages(6)==1&&JournalRules.pages(7)==2);
  check(JournalRules.page(9,7)==1&&JournalRules.page(-1,7)==0);
  check(JournalRules.join((short)JournalRules.low(1_000_000_000),(short)JournalRules.high(1_000_000_000))==1_000_000_000);
  check(JournalRules.bounded("x".repeat(90)).length()==64);
  check(JournalRules.technologyMask(new ResearchProfile())==1);
  System.out.println("PASS: "+n+" checks (scientific journal)");
 }
}
