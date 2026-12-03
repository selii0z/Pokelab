import io.github.selii0z.pokelab.energy.ControlTokens;
public class ControlTokensTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var t=new ControlTokens<String>();String a=new String("machine"),b=new String("machine");
  int first=t.token(a),second=t.token(b);check(first==20&&second==21);check(t.target(first)==a&&t.target(second)==b);check(t.token(a)==first);check(t.token(null)==0);
  for(int i=22;i<=119;i++)check(t.token(new String("m"+i))==i);
  check(t.token(new String("new"))==0);check(t.token(a)==first);check(t.target(120)==null);check(t.target(first)==a);
  System.out.println("PASS: "+n+" checks (stable session control targets)");
 }
}
