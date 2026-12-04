import io.github.selii0z.pokelab.chromatology.ExceptionalChamberVisual;
import io.github.selii0z.pokelab.chromatology.ExceptionalChamberMotion;
import static io.github.selii0z.pokelab.chromatology.ExceptionalChamberVisual.*;
public final class ExceptionalVisualTest{
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(mode(false,true,true,true,100)==OFF);
        check(mode(true,false,false,false,0)==OFF);
        check(mode(true,false,false,false,1)==STANDBY);
        check(mode(true,true,true,false,0)==WORKING);
        check(mode(true,true,false,false,100)==PAUSED);
        check(mode(true,false,false,true,0)==READY);
        for(long key:new long[]{0,-27,Long.MIN_VALUE,Long.MAX_VALUE}){
            int[] n=new int[5];
            for(int t=0;t<20;t++)for(int m=0;m<5;m++)n[m]+=particles(t,key,m);
            check(n[OFF]==0&&n[STANDBY]==15&&n[WORKING]==40&&n[PAUSED]==0&&n[READY]==4);
        }
        var idle=ExceptionalChamberMotion.frame(10,0,STANDBY);
        var running=ExceptionalChamberMotion.frame(10,0,WORKING);
        check(running.lowerDegrees()==2*idle.lowerDegrees());
        check(ExceptionalChamberMotion.frame(10,0,PAUSED).lowerDegrees()==0);
        check(ExceptionalChamberMotion.frame(10,0,READY).lowerDegrees()==0);
        check(light(WORKING)>light(STANDBY));
        System.out.println("PASS: visual modes, motion and bounded particles");
    }
}
