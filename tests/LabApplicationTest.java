import io.github.selii0z.pokelab.research.*;
import java.util.*;
public class LabApplicationTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(LabApplication.values().length==12);
  int initial=1<<Technology.FOUNDATIONS.ordinal(),all=-1;
  Set<Integer> ids=new HashSet<>();
  for(var app:LabApplication.values()){
   check(ids.add(app.button()));check(LabApplication.fromButton(app.button())==app);
   check(app.button()>=JournalRules.SELECT_BASE+Technology.values().length&&app.button()<JournalRules.UNLOCK_BASE);
   check(app.available(all));check(app.tab!=LabApplication.HOME_TAB);
   if(app.branch!=null)check(ResearchBranch.at(app.page())==app.branch&&app.tab==1);
  }
  check(!LabApplication.SHINY.available(initial));check(!LabApplication.FOSSILS.available(initial));
  check(LabApplication.GENETICS.available(initial)&&LabApplication.ENGINEERING.available(initial));
  check(LabApplication.SHINY.available(1<<Technology.CHROMATOLOGY.ordinal()));
  check(LabApplication.fromButton(39)==null&&LabApplication.fromButton(52)==null);
  System.out.println("PASS: "+n+" checks (OS app routing and research gates)");
 }
}
