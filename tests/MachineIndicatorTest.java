import io.github.selii0z.pokelab.client.MachineIndicator;
public final class MachineIndicatorTest {
    private static void check(MachineIndicator expected,boolean allowed,int status,boolean output,boolean ready,int energy,int cost,boolean auto,boolean signal){
        if(MachineIndicator.production(allowed,status,output,ready,energy,cost,auto,signal)!=expected)throw new AssertionError(expected);
    }
    public static void main(String[] args){
        check(MachineIndicator.LOCKED,false,1,false,true,100,20,false,true);
        check(MachineIndicator.ACTIVE,true,1,false,true,0,20,false,true);
        check(MachineIndicator.POWER,true,2,false,true,0,20,false,true);
        check(MachineIndicator.OUTPUT,true,0,true,false,100,20,false,true);
        check(MachineIndicator.WAIT,true,0,false,false,0,20,false,true);
        check(MachineIndicator.SIGNAL,true,0,false,true,100,20,true,false);
        check(MachineIndicator.POWER,true,0,false,true,19,20,false,true);
        check(MachineIndicator.READY,true,0,false,true,20,20,false,false);
        System.out.println("PASS: production indicator precedence");
    }
}
