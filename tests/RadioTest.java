import io.github.selii0z.pokelab.ecology.radio.RadioRules;
public class RadioTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(RadioRules.within(2048,0,RadioRules.LINK_RANGE));
  check(!RadioRules.within(2048,1,RadioRules.LINK_RANGE));
  check(!RadioRules.within(Long.MIN_VALUE,0,RadioRules.MAX_RANGE));
  check(RadioRules.within(1024,0,RadioRules.ANTENNA_RANGE));
  check(RadioRules.quantize(Long.MAX_VALUE)==16384);
  check(RadioRules.quantize(Long.MIN_VALUE)==-16384);
  check(RadioRules.quantize(-17)==-32);
  check(RadioRules.band(16384,0)==16256);
  check(RadioRules.online(19,20)&&!RadioRules.online(20,20)&&!RadioRules.online(0,-1));
  check(RadioRules.MAX_NODES==16&&RadioRules.MAX_LINKS==4);
  System.out.println("PASS: "+n+" checks (radio boundaries)");
 }
}
