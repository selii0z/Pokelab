import io.github.selii0z.pokelab.energy.EnergyBuffer;
public class EnergyTest {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("Check "+checks);}
    public static void main(String[] args){
        var b=new EnergyBuffer(20000);
        check(b.stored()==0);check(b.receive(80,true)==80&&b.stored()==0);
        check(b.receive(80,false)==80&&b.stored()==80);check(b.extract(20,true)==20&&b.stored()==80);
        check(b.consumeExact(20)&&b.stored()==60);check(!b.consumeExact(61)&&b.stored()==60);
        check(b.receive(Integer.MAX_VALUE,false)==19940&&b.stored()==20000);
        check(b.receive(80,false)==0);check(b.extract(Integer.MAX_VALUE,false)==20000&&b.stored()==0);
        check(b.extract(-1,false)==0&&b.receive(-1,false)==0);check(!b.consumeExact(-1));
        b.restore(-1);check(b.stored()==0);b.restore(30000);check(b.stored()==20000);
        var source=new EnergyBuffer(20000);source.receive(100,false);b.restore(19975);
        int sent=b.receive(Math.min(80,source.stored()),false);source.extract(sent,false);
        check(sent==25&&source.stored()==75&&b.stored()==20000);
        System.out.println("PASS: "+checks+" checks (energy buffer)");
    }
}
