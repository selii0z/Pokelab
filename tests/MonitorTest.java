import io.github.selii0z.pokelab.energy.MonitorMath;
public class MonitorTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(MonitorMath.percent(5000000,5000000)==100);check(MonitorMath.percent(100,0)==0);
  check(MonitorMath.percent(-1,100)==0);check(MonitorMath.percent(51,100)==51);
  check(MonitorMath.low(9,100));check(!MonitorMath.low(10,100));
  check(MonitorMath.rate10(800,20)==400);check(MonitorMath.rate10(5,20)==3);
  check(MonitorMath.rate10(-1,20)==-1);check(MonitorMath.rate10(1,0)==-1);
  check(MonitorMath.add(Long.MAX_VALUE-1,2)==Long.MAX_VALUE);
  check(MonitorMath.add(10,-1)==10);check(MonitorMath.pages(64)==11);check(MonitorMath.pages(0)==1);
  System.out.println("PASS: "+n+" checks (monitor arithmetic and bounds)");
 }
}
