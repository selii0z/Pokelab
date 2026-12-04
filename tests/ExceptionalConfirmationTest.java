import io.github.selii0z.pokelab.chromatology.*;
import static io.github.selii0z.pokelab.chromatology.ExceptionalConfirmation.Action.*;
import static io.github.selii0z.pokelab.chromatology.ExceptionalProductionPolicy.Decision.*;
public final class ExceptionalConfirmationTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        var c=new ExceptionalConfirmation();
        var cancel=new ExceptionalConfirmation.Selection(CANCEL,2,10);
        var changed=new ExceptionalConfirmation.Selection(CANCEL,2,11);
        int a=c.arm(cancel,100);
        check(a==ExceptionalConfirmation.FIRST&&c.remaining(100)==200&&c.arm(cancel,100)==0);
        check(!c.consume(a+1,cancel,101)&&c.token()==a);
        check(!c.consume(a,changed,101)&&c.token()==0);
        int b=c.arm(cancel,200);check(b!=a);
        check(!c.consume(a,cancel,201)&&c.consume(b,cancel,201)&&!c.consume(b,cancel,201));
        int d=c.arm(cancel,300);check(!c.consume(d,cancel,500));
        int e=c.arm(cancel,700);check(!c.consume(e,cancel,699));
        int f=c.arm(cancel,800);check(!c.consume(f,new ExceptionalConfirmation.Selection(START,2,10),801));
        var all=new ExceptionalProductionPolicy.Checks(true,false,false,true,true,true,true,true,true,true,true);
        check(ExceptionalProductionPolicy.decide(all)==READY&&!ExceptionalProductionPolicy.enabled());
        check(ExceptionalProductionPolicy.decide(new ExceptionalProductionPolicy.Checks(true,false,false,true,true,false,true,true,true,true,true))==UNAPPROVED);
        check(ExceptionalProductionPolicy.decide(new ExceptionalProductionPolicy.Checks(true,false,false,true,true,true,true,true,false,true,true))==RAID_UNVERIFIED);
        check(ExceptionalProductionPolicy.decide(new ExceptionalProductionPolicy.Checks(false,false,false,true,true,true,true,true,true,true,true))==DENIED);
        check(ExceptionalProductionPolicy.decide(new ExceptionalProductionPolicy.Checks(true,false,true,true,true,true,true,true,true,true,true))==HELD);
        System.out.println("PASS: single-use confirmation, stale revision, timeout and fail-closed policy");
    }
}
