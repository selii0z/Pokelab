import io.github.selii0z.pokelab.security.MemberActions;
import java.util.*;
public class MemberActionsTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  UUID owner=new UUID(1,1),user=new UUID(1,2);
  check(MemberActions.allowed(owner,user,false,true,true,31));
  check(!MemberActions.allowed(owner,user,false,true,true,32));
  check(!MemberActions.allowed(owner,owner,false,true,true,0));
  check(!MemberActions.allowed(owner,user,false,false,true,0));
  check(!MemberActions.allowed(owner,user,true,true,true,0));
  check(MemberActions.allowed(owner,user,true,false,false,32));
  check(!MemberActions.allowed(owner,user,false,true,false,0));
  check(!MemberActions.allowed(null,user,false,true,true,0));
  var t=new MemberActions();var grant=new MemberActions.Action(user,true);var revoke=new MemberActions.Action(user,false);
  int a=t.token(grant);check(a==20);check(t.token(grant)==a);check(t.consume(a).equals(grant));check(t.consume(a)==null);
  int b=t.token(revoke);check(b==21);t.retain(List.of());check(t.get(b)==null);
  check(t.token(grant)==22);t.retain(List.of(grant));check(t.get(22).equals(grant));
  for(int i=23;i<=127;i++)check(t.token(new MemberActions.Action(new UUID(2,i),true))==i);
  check(t.exhausted());check(t.token(new MemberActions.Action(owner,false))==0);
  System.out.println("PASS: "+n+" checks (member permissions and stable one-use actions)");
 }
}
