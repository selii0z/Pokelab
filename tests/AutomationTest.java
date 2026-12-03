import io.github.selii0z.pokelab.automation.AutomationRules;
public class AutomationTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(AutomationRules.input(true,false,false,0,3));
  check(!AutomationRules.input(false,false,false,0,3));
  check(!AutomationRules.input(true,true,false,0,3));
  check(!AutomationRules.input(true,false,true,0,3));
  check(!AutomationRules.input(true,false,false,3,3));
  check(!AutomationRules.input(true,false,false,-1,3));
  check(AutomationRules.output(true,true,3,3));
  check(!AutomationRules.output(true,false,3,3));
  check(!AutomationRules.output(false,true,3,3));
  check(!AutomationRules.output(true,true,0,3));
  check(AutomationRules.accepted(60,64,10,true)==4);
  check(AutomationRules.accepted(64,64,10,true)==0);
  check(AutomationRules.accepted(0,64,10,false)==0);
  check(AutomationRules.accepted(0,64,Integer.MAX_VALUE,true)==64);
  check(AutomationRules.accepted(-1,64,1,true)==0);
  check(AutomationRules.shouldStart(true,false,20));
  check(!AutomationRules.shouldStart(true,true,20));
  check(!AutomationRules.shouldStart(false,false,20));
  check(!AutomationRules.shouldStart(true,false,21));
  System.out.println("PASS: "+n+" checks (automation sided access and scheduling)");
 }
}
