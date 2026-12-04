import io.github.selii0z.pokelab.chromatology.ExceptionalTransfer;
import java.util.List;
import java.util.ArrayList;
public final class ExceptionalTransferTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        var t=List.of(new ExceptionalTransfer.Target(0,64,true),new ExceptionalTransfer.Target(54,4,false),new ExceptionalTransfer.Target(55,1,true));
        var p=ExceptionalTransfer.plan(10,t);
        check(p.moved()==10&&p.moves().equals(List.of(new ExceptionalTransfer.Move(54,4),new ExceptionalTransfer.Move(0,6))));
        check(ExceptionalTransfer.plan(100,t).moved()==69);
        check(ExceptionalTransfer.plan(0,t).moves().isEmpty());
        check(ExceptionalTransfer.plan(64,List.of()).moved()==0);
        var shards=new ArrayList<ExceptionalTransfer.Target>();
        for(int i=0;i<108;i++)shards.add(new ExceptionalTransfer.Target(i,1,true));
        check(ExceptionalTransfer.plan(1,shards).moves().equals(List.of(new ExceptionalTransfer.Move(0,1))));
        check(ExceptionalTransfer.plan(108,shards).moved()==108);
        try{ExceptionalTransfer.plan(1,List.of(t.getFirst(),t.getFirst()));throw new AssertionError();}catch(IllegalArgumentException expected){}
        var rng=new java.util.Random(24);
        for(int n=0;n<1000;n++){
            var targets=new ArrayList<ExceptionalTransfer.Target>();int total=0;
            for(int i=0;i<108;i++){int cap=rng.nextInt(65);targets.add(new ExceptionalTransfer.Target(i,cap,rng.nextBoolean()));total+=cap;}
            int request=rng.nextInt(10000);var plan=ExceptionalTransfer.plan(request,targets);
            check(plan.moved()==Math.min(request,total));
            check(plan.moves().stream().mapToInt(ExceptionalTransfer.Move::count).sum()==plan.moved());
            for(var m:plan.moves())check(m.count()>0&&m.count()<=targets.get(m.slot()).capacity());
        }
        System.out.println("PASS: bounded quick-move planning, merge-first and conservation");
    }
}
