import io.github.selii0z.pokelab.genetics.*;
import java.util.UUID;
public class GeneticAuditTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  UUID id=new UUID(1,2),actor=new UUID(3,4);
  var c=new EditConfirmation();var sel=new EditConfirmation.Selection(id,2,20,0);
  int first=c.arm(sel,100);check(first==32);check(c.arm(sel,100)==0);
  check(!c.consume(first+1,sel,101));check(c.valid(sel,101));
  check(!c.valid(new EditConfirmation.Selection(id,2,20,1),101));
  check(!c.valid(new EditConfirmation.Selection(id,3,20,0),101));
  check(c.consume(first,sel,299));check(!c.consume(first,sel,299));
  int second=c.arm(sel,300);check(second!=first);check(!c.consume(first,sel,301));check(!c.consume(second,sel,500));
  int third=c.arm(sel,600);check(!c.consume(third,sel,599));
  for(int i=35;i<=127;i++){check(c.arm(sel,1000)==i);c.cancel();}
  check(c.exhausted());check(c.arm(sel,1000)==0);
  var e=new EditRecord(1,2,20,actor,100,EditRecord.RESERVED);
  check(e.finish(true).status()==EditRecord.APPLIED&&e.finish(false).status()==EditRecord.UNCERTAIN);
  try{new EditRecord(4,2,20,actor,100,1);throw new AssertionError("limit");}catch(IllegalArgumentException expected){n++;}
  try{new EditRecord(1,2,31,actor,100,1);throw new AssertionError("IV");}catch(IllegalArgumentException expected){n++;}
  System.out.println("PASS: "+n+" checks (one-use confirmation and audit bounds)");
 }
}
