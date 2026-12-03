import io.github.selii0z.pokelab.research.*;
import java.util.*;
public class SpeciesStudyTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var s=new SpeciesStudy();var v=new VariantLog();var p=new ResearchProfile();UUID a=new UUID(0,1);
  check(s.observe(a,false));for(int i=0;i<100;i++)check(!s.observe(a,false));
  check(s.progress(StudyGoal.SPECIMENS,0,v)==1);
  check(s.observe(new UUID(0,2),true));check(s.observe(new UUID(0,3),false));
  check(!s.observe(new UUID(0,4),false));check(s.specimens().size()==3);
  check(s.percent(1,v)==66);check(s.percent(2,v)==100);
  check(!s.claim(StudyGoal.SPECIMENS,2,v,p));
  p.award(200);p.unlock(Technology.FIELD_SCANNER);p.unlock(Technology.BIOLOGY);
  check(s.claim(StudyGoal.SPECIMENS,2,v,p));check(!s.claim(StudyGoal.SPECIMENS,2,v,p));
  check(s.claim(StudyGoal.HABITATS,2,v,p));check(s.claim(StudyGoal.OWNED,2,v,p));
  check(!s.claim(StudyGoal.SHINY,2,v,p));check(!s.claim(StudyGoal.ALTERNATE,2,v,p));
  v.record("alola",true);check(s.claim(StudyGoal.ALTERNATE,2,v,p));check(s.claim(StudyGoal.SHINY,2,v,p));
  check(p.xp()==725&&p.points()==600);
  var copy=SpeciesStudy.restore(s.specimens(),s.owned(),s.flags());
  check(copy.percent(2,v)==100);check(!copy.claim(StudyGoal.SHINY,2,v,p));
  System.out.println("PASS: "+n+" checks (species studies and lifetime claims)");
 }
}
