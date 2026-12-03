import io.github.selii0z.pokelab.research.*;
public class MissionTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var m=new MissionProgress();var p=new ResearchProfile();
  for(int i=0;i<100;i++)m.observe("pikachu",4);
  check(m.progress(Mission.DAILY,0)==1);
  check(!m.claim(Mission.DAILY,0,4,p));
  for(int i=0;i<25;i++)m.observe("species"+i,4);
  check(m.progress(Mission.DAILY,0)==5&&m.progress(Mission.WEEKLY,0)==25);
  check(m.claim(Mission.DAILY,0,4,p));check(!m.claim(Mission.DAILY,0,4,p));check(p.points()==100);
  check(m.claim(Mission.WEEKLY,0,4,p));check(p.xp()==700);
  check(m.claim(Mission.DISCOVER_10,10,4,p));check(!m.claim(Mission.DISCOVER_10,10,4,p));
  var restored=MissionProgress.restore(m.day(),m.week(),m.flags(),m.daily(),m.weekly());
  check(!restored.claim(Mission.DAILY,0,4,p));check(!restored.claim(Mission.DAILY,0,3,p));
  restored.advance(5);check(!restored.claimed(Mission.DAILY)&&restored.progress(Mission.DAILY,0)==0);
  check(restored.claimed(Mission.WEEKLY));check(restored.claimed(Mission.DISCOVER_10));
  restored.advance(11);check(!restored.claimed(Mission.WEEKLY)&&restored.progress(Mission.WEEKLY,0)==0);
  check(restored.claimed(Mission.DISCOVER_10));
  check(MissionProgress.weekOf(3)==0&&MissionProgress.weekOf(4)==1);
  System.out.println("PASS: "+n+" checks (mission rewards and resets)");
 }
}
