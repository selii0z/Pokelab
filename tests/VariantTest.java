import io.github.selii0z.pokelab.research.VariantLog;
public class VariantTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var v=new VariantLog();
  check(v.forms().size()==1&&v.forms().get(0).equals(VariantLog.STANDARD));
  check(v.flags(VariantLog.STANDARD)==0);
  check(v.record("alola",false));check(!v.record("alola",false));check(v.record("alola",true));
  check(v.flags("alola")==3);check(v.flags(VariantLog.STANDARD)==0);
  check(!v.record("",true));check(!v.record("a".repeat(65),true));check(!v.record("a\nb",true));
  var copy=new VariantLog();v.entries().forEach(copy::merge);check(copy.flags("alola")==3);
  for(int i=0;i<100;i++)v.record("test"+i,false);
  check(v.entries().size()==VariantLog.LIMIT);check(v.forms().size()<=VariantLog.LIMIT+1);
  check(v.record("alola",true)==false);check(v.record("test0",true));check(v.flags("test0")==3);
  System.out.println("PASS: "+n+" checks (observed form and shiny flags)");
 }
}
