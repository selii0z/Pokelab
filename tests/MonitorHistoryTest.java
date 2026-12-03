import io.github.selii0z.pokelab.energy.MonitorHistory;
public class MonitorHistoryTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var h=new MonitorHistory();
  check(h.samples().isEmpty());for(int i=0;i<35;i++)h.add(i,i*2);
  check(h.samples().size()==30);check(h.samples().get(0).production()==5);check(h.samples().get(29).consumption()==68);
  h.add(-1,5);check(h.samples().isEmpty());h.add(0,0);check(h.samples().size()==1);
  check(MonitorHistory.height(50,100,96)==48);check(MonitorHistory.height(Integer.MAX_VALUE,Integer.MAX_VALUE,96)==96);
  check(MonitorHistory.height(0,100,96)==0);check(MonitorHistory.height(50,0,96)==0);
  check(MonitorHistory.balance(1200,1400)==-200);check(MonitorHistory.balance(0,Integer.MAX_VALUE)==-Integer.MAX_VALUE);
  check(MonitorHistory.balance(-1,50)==0);
  System.out.println("PASS: "+n+" checks (bounded monitor history and chart scaling)");
 }
}
