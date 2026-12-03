import io.github.selii0z.pokelab.security.SessionRules;
import io.github.selii0z.pokelab.genetics.*;
import io.github.selii0z.pokelab.chromatology.*;
import java.util.UUID;
public final class MultiplayerSessionTest {
    private static int n;
    private static void check(boolean b){if(!b)throw new AssertionError("Check "+(n+1));n++;}
    public static void main(String[] args){
        for(int mask=0;mask<8;mask++){
            boolean same=(mask&1)!=0,alive=(mask&2)!=0,spectator=(mask&4)!=0;
            check(SessionRules.actor(same,alive,spectator)==(mask==3));
        }
        for(int mask=0;mask<16;mask++){
            boolean same=(mask&1)!=0,loaded=(mask&2)!=0,block=(mask&4)!=0,entity=(mask&8)!=0;
            check(SessionRules.location(same,loaded,64,block,entity)==(mask==15));
        }
        for(double distance:new double[]{-1,64.01,Double.NaN,Double.POSITIVE_INFINITY})
            check(!SessionRules.location(true,true,distance,true,true));
        check(SessionRules.location(true,true,0,true,true));
        UUID a=new UUID(1,1),b=new UUID(1,2);
        var first=new EditConfirmation();var second=new EditConfirmation();
        var original=new EditConfirmation.Selection(a,0,29,0);
        check(first.arm(original,-1)==0);
        int token=first.arm(original,100);
        check(token>0);check(!second.consume(token,original,101));
        check(!first.consume(token,new EditConfirmation.Selection(b,0,29,0),101));
        check(!first.consume(token,original,102));
        int next=first.arm(original,102);check(next!=token);
        check(!first.consume(next,new EditConfirmation.Selection(a,0,29,1),103));
        int last=first.arm(original,105);first.cancel();check(!first.consume(last,original,106));
        var scan=new ChromaticScan();var other=new ChromaticScan();
        var shiny=new ChromaticScan.Specimen(a,"cobblemon:pikachu","standard",true);
        check(scan.start(shiny,0));check(other.complete(shiny,100)==null);
        check(scan.complete(new ChromaticScan.Specimen(b,"cobblemon:pikachu","standard",true),100)==null);
        check(!scan.running());check(scan.start(shiny,200));
        check(scan.complete(shiny,299)==null);check(scan.complete(shiny,300).equals(shiny));
        check(scan.complete(shiny,301)==null);
        System.out.println("PASS: "+n+" checks (session access, identity, replay and scan isolation)");
    }
}
