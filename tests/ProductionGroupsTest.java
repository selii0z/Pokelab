import io.github.selii0z.pokelab.energy.*;
import java.util.*;
public class ProductionGroupsTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(ProductionGroups.next(4)==0);check(ProductionGroups.restore(-1)==0);check(ProductionGroups.restore(5)==0);
  check(ProductionGroups.matches(0,0));check(ProductionGroups.matches(0,4));check(ProductionGroups.matches(2,2));check(!ProductionGroups.matches(2,1));
  check(ProductionGroups.held(true,false));check(ProductionGroups.held(false,true));check(!ProductionGroups.held(false,false));
  var p=new BulkPlan<String>();var a=new String("a");var b=new String("b");
  check(p.arm(1,true,List.of(a,b),100));int t=p.ticket();check(t==120);check(p.count()==2);check(p.valid(1,List.of(b,a),299));
  check(!p.valid(1,List.of(new String("a"),b),101));check(!p.valid(2,List.of(a,b),101));check(!p.valid(1,List.of(a,b),300));
  check(!p.consume(t+1,1,List.of(a,b),101));check(p.consume(t,1,List.of(a,b),101));check(!p.consume(t,1,List.of(a,b),101));
  check(!p.arm(0,false,List.of(),100));check(p.arm(0,false,List.of(a),100));check(p.ticket()==121);check(!p.consume(121,0,List.of(b),101));
  for(int i=122;i<=127;i++){check(p.arm(0,true,List.of(a),100));check(p.ticket()==i);p.cancel();}
  check(p.exhausted());check(!p.arm(0,true,List.of(a),100));
  System.out.println("PASS: "+n+" checks (production group scope and confirmation)");
 }
}
