import io.github.selii0z.pokelab.chromatology.ExceptionalChamberEffects;
public final class ExceptionalChamberEffectsTest{
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        for(long key:new long[]{0,5,-59,Long.MAX_VALUE,Long.MIN_VALUE}){
            int p=0,h=0,c=0;
            for(long t=0;t<320;t++){
                check(!ExceptionalChamberEffects.particleTick(t,key,false));
                check(!ExceptionalChamberEffects.humTick(t,key,false));
                check(!ExceptionalChamberEffects.chimeTick(t,key,false));
                if(ExceptionalChamberEffects.particleTick(t,key,true))p++;
                if(ExceptionalChamberEffects.humTick(t,key,true))h++;
                if(ExceptionalChamberEffects.chimeTick(t,key,true))c++;
                check(!(ExceptionalChamberEffects.humTick(t,key,true)&&ExceptionalChamberEffects.chimeTick(t,key,true)));
            }
            check(p==80&&h==2&&c==1);
        }
        System.out.println("PASS: bounded chamber ambience, particles and idle silence");
    }
}
