import io.github.selii0z.pokelab.ecology.RadarMath;
public class RadarTest {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("Check "+checks);}
    public static void main(String[] args){
        check(RadarMath.within(512,0));check(!RadarMath.within(512,1));
        check(RadarMath.within(-256,-256));check(!RadarMath.within(Long.MIN_VALUE,0));
        check(RadarMath.quantize(17)==32);check(RadarMath.quantize(-17)==-32);
        check(RadarMath.quantize(9000)==512);check(RadarMath.quantize(-9000)==-512);
        check(RadarMath.species(RadarMath.speciesCode("mareep")).equals("mareep"));
        check(RadarMath.speciesCode("unknown")==0);check(RadarMath.species(-1).isEmpty());
        check(RadarMath.seconds(21)==2);check(RadarMath.seconds(Long.MAX_VALUE)==32767);
        check(RadarMath.band(129,0)==128);check(RadarMath.band(512,0)==512);
        System.out.println("PASS: "+checks+" checks (radar snapshots)");
    }
}
