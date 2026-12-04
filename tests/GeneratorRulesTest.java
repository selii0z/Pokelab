import static io.github.selii0z.pokelab.energy.GeneratorRules.*;
public class GeneratorRulesTest{
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(CAPACITY==100000&&RATE==40&&OUTPUT==80&&SLOTS==4);
        check(remaining(0,256)==204800&&seconds(204800)==10240);
        check(remaining(800,256)==205600&&seconds(205600)==10280);
        check(remaining(-1,-1)==0&&remaining(999,999)==205600);
        check(total(20000,8000,8000)==188000);
        check(total(0,0,999)==0&&total(0,0,1000)==20000);
        check(total(20000,256*8000,8000)==MAX_REMAINING);
        check(room(99960)&&!room(99961)&&!room(-1));
        for(int n:new int[]{0,65535,65536,CAPACITY,205600})check(join((short)low(n),(short)high(n))==n);
        System.out.println("PASS: thermal autonomy, buffer thresholds and split words");
    }
}
