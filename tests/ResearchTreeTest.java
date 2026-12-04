import io.github.selii0z.pokelab.research.*;
import java.util.*;
import static io.github.selii0z.pokelab.research.ResearchProfile.Result.*;
public class ResearchTreeTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(ResearchBranch.values().length==8);
  Set<Technology> all=EnumSet.noneOf(Technology.class);
  for(var branch:ResearchBranch.values()){check(branch.nodes.size()<=5);all.addAll(branch.nodes);}
  check(all.size()==Technology.values().length);
  check(ResearchBranch.at(-1)==ResearchBranch.INCUBATION);
  check(JournalRules.technology(-1)==null&&JournalRules.technology(99)==null);
  var p=new ResearchProfile();int mask=JournalRules.technologyMask(p);
  check(JournalRules.eligibility(mask,0,0,Technology.FOUNDATIONS)==ALREADY_UNLOCKED);
  check(JournalRules.eligibility(mask,9000,9000,Technology.RADAR_III)==MISSING_PREREQUISITES);
  check(JournalRules.eligibility(mask,24,24,Technology.FIELD_SCANNER)==INSUFFICIENT_XP);
  check(JournalRules.eligibility(mask,25,24,Technology.FIELD_SCANNER)==INSUFFICIENT_POINTS);
  p.award(25);
  check(JournalRules.eligibility(mask,p.xp(),p.points(),Technology.FIELD_SCANNER)==UNLOCKED);
  check(p.unlock(Technology.FIELD_SCANNER)==UNLOCKED&&p.points()==0);
  check(p.unlock(Technology.FIELD_SCANNER)==ALREADY_UNLOCKED&&p.points()==0);
  check(JournalRules.known(JournalRules.technologyMask(p),Technology.FIELD_SCANNER));
  var unlocked=new ResearchProfile(16000,2500,EnumSet.of(Technology.FOUNDATIONS,Technology.INCUBATION,Technology.EMBRYO_SCAN,Technology.GENETICS,Technology.GENETIC_OPTIMIZATION,Technology.CHROMATOLOGY,Technology.BIOCHEMISTRY,Technology.ENGINEERING));
  check(unlocked.unlock(Technology.EXCEPTIONAL_CRYSTALLIZATION)==UNLOCKED);
  check(unlocked.points()==0);
  check(ResearchProfile.restore(unlocked.xp(),unlocked.points(),unlocked.unlocked()).unlocked().equals(unlocked.unlocked()));
  check(new ResearchProfile(16000,2500,EnumSet.of(Technology.FOUNDATIONS)).unlock(Technology.EXCEPTIONAL_CRYSTALLIZATION)==MISSING_PREREQUISITES);
  System.out.println("PASS: "+n+" checks (research tree)");
 }
}
