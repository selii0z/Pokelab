import io.github.selii0z.pokelab.client.UiStyle;
public class UiStyleTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(UiStyle.values().length==10);
  check(UiStyle.INCUBATION.accent==0xff64d9d4);
  check(UiStyle.CRYOGENIC.accent==0xff81ccf4);
  for(var style:UiStyle.values())check((style.accent>>>24)==255);
  check(UiStyle.fillWidth(100,0,100)==0);
  check(UiStyle.fillWidth(100,50,100)==50);
  check(UiStyle.fillWidth(26,50,100)==13);
  check(UiStyle.fillWidth(100,-1,100)==0);
  check(UiStyle.fillWidth(100,200,100)==100);
  check(UiStyle.fillWidth(100,1,0)==0);
  check(UiStyle.fillWidth(-1,1,1)==0);
  check(UiStyle.fillWidth(100,Long.MAX_VALUE,Long.MAX_VALUE)==100);
  check(UiStyle.fillWidth(100,Long.MAX_VALUE/2,Long.MAX_VALUE)==50);
  for(int i=0;i<101;i++)check(UiStyle.fillWidth(100,i,100)>=0&&UiStyle.fillWidth(100,i,100)<=100);
  check(UiStyle.frameAccent(1)==UiStyle.CHROMATIC.accent);
  check(UiStyle.frameAccent(2)==UiStyle.ENGINEERING.accent);
  check(UiStyle.frameAccent(3)==UiStyle.ECOLOGY.accent);
  check(UiStyle.frameAccent(-1)==UiStyle.RESEARCH.accent);
  System.out.println("PASS: "+n+" checks (scientific UI colors and bounded progress)");
 }
}
