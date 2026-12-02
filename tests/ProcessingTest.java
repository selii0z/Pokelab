import io.github.selii0z.pokelab.machine.ProcessingCycle;
public class ProcessingTest {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("Check "+checks);}
    public static void main(String[] args){
        int p=0;for(int i=0;i<199;i++)p=ProcessingCycle.advance(p,true);
        check(p==199);check(!ProcessingCycle.complete(p));check(ProcessingCycle.complete(ProcessingCycle.advance(p,true)));
        check(ProcessingCycle.advance(p,false)==0);check(ProcessingCycle.restore(-4)==0);
        check(ProcessingCycle.restore(999)==199);check(ProcessingCycle.restore(76)==76);
        check(ProcessingCycle.advance(0,false)==0);
        System.out.println("PASS: "+checks+" checks (processing clock)");
    }
}
