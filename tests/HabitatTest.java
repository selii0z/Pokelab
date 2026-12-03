import io.github.selii0z.pokelab.research.HabitatLog;
public class HabitatTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var h=new HabitatLog();
  check(!h.record(null));check(!h.record(""));check(!h.record("a".repeat(257)));
  check(h.record("minecraft:plains"));check(!h.record("minecraft:plains"));
  for(int i=0;i<4;i++)check(h.record("test:biome_"+i));
  check(!h.record("test:extra"));check(h.entries().size()==5);
  check(h.entries().get(0).equals("minecraft:plains"));
  System.out.println("PASS: "+n+" checks (bounded habitat records)");
 }
}
