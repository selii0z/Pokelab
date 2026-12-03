import io.github.selii0z.pokelab.security.MachineAudit;
import java.util.UUID;
public class MachineAuditTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  var a=new MachineAudit();var id=new UUID(1,2);
  for(int i=0;i<70;i++)a.add(i,id,"Player",i%2==0?MachineAudit.Kind.GRANT:MachineAudit.Kind.HOLD,"test");
  check(a.oldest().size()==64);check(a.oldest().get(0).tick()==6);check(a.newest(0).get(0).tick()==69);
  check(a.newest(1).size()==32);check(a.newest(2).size()==32);check(a.newest(3).isEmpty());
  a.add(-1,id,"Player",MachineAudit.Kind.NAME,"");check(a.newest(0).get(0).tick()==69);
  a.add(70,id,"x".repeat(100),MachineAudit.Kind.NAME,"hello\nworld\u00a7");check(a.newest(0).get(0).name().length()==40);check(a.newest(0).get(0).detail().equals("helloworld"));
  check(MachineAudit.Kind.byId(-1)==null&&MachineAudit.Kind.byId(99)==null);a.clear();check(a.oldest().isEmpty());
  System.out.println("PASS: "+n+" checks (bounded machine audit and filters)");
 }
}
