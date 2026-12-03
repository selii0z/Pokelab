import io.github.selii0z.pokelab.automation.AutomationConfig;
import java.util.Arrays;
public class AutomationConfigTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var c=new AutomationConfig();
  check(c.role(0)==2);for(int i=1;i<6;i++)check(c.role(i)==1);
  check(Arrays.equals(c.slots(true,0,3),new int[]{3}));
  check(Arrays.equals(c.slots(true,1,3),new int[]{0,1,2}));
  check(c.slots(false,1,3).length==0);
  c.cycle(1);check(c.role(1)==2);check(Arrays.equals(c.slots(true,1,3),new int[]{3}));
  c.cycle(1);check(c.role(1)==0);check(c.slots(true,1,3).length==0);c.cycle(1);check(c.role(1)==1);
  c.cycle(-1);c.cycle(6);check(c.faces()==AutomationConfig.DEFAULT_FACES);
  check(c.permits(true)&&c.permits(false));c.cycleRedstone();check(c.permits(true)&&!c.permits(false));c.cycleRedstone();check(!c.permits(true)&&c.permits(false));
  var copy=new AutomationConfig();copy.restore(c.faces(),c.redstone());check(copy.faces()==c.faces()&&copy.redstone()==c.redstone());
  copy.restore(-1,99);check(copy.faces()==0&&copy.redstone()==0);check(copy.role(-1)==0&&copy.role(6)==0);
  System.out.println("PASS: "+n+" checks (face configuration and redstone)");
 }
}
