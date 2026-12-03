import io.github.selii0z.pokelab.research.*;
import static io.github.selii0z.pokelab.research.NotificationSummary.Category.*;
import java.util.*;
public class NotificationSummaryTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var p=new ResearchProfile();var m=new MissionProgress();
  var s=NotificationSummary.read(p,m,0,0,0,0,0,0);check(s.total()==0);
  p.award(25);s=NotificationSummary.read(p,m,0,0,0,0,0,0);check(s.count(RESEARCH)==1&&s.first()==Technology.FIELD_SCANNER);
  check(NotificationSummary.branch(s.first())!=null);
  for(int i=0;i<5;i++)m.observe("s"+i,20000);
  s=NotificationSummary.read(p,m,5,15,0,60,0,0);check(s.count(MISSIONS)==1);check(s.count(FOSSILS)==0&&s.count(SHINY)==0&&s.count(ESSENCE)==0);
  var full=new ResearchProfile(100000,100000,EnumSet.allOf(Technology.class));
  s=NotificationSummary.read(full,m,250,15,0,60,0,0);
  check(s.count(RESEARCH)==0&&s.count(FOSSILS)==3&&s.count(SHINY)==4&&s.count(ESSENCE)==4);
  s=NotificationSummary.read(full,m,250,15,7,60,15,15);check(s.count(FOSSILS)==0&&s.count(SHINY)==0&&s.count(ESSENCE)==0);
  var max=new ResearchProfile(ResearchProfile.MAX,ResearchProfile.MAX,EnumSet.allOf(Technology.class));
  s=NotificationSummary.read(max,m,250,15,0,60,0,0);check(s.total()==4&&s.count(ESSENCE)==4);
  for(var c:NotificationSummary.Category.values())check(NotificationSummary.category(NotificationSummary.FIRST+c.ordinal())==c);
  check(NotificationSummary.category(51)==null&&NotificationSummary.category(57)==null);
  System.out.println("PASS: "+n+" checks (notification readiness and routing)");
 }
}
