import io.github.selii0z.pokelab.chromatology.ExceptionalChamberMotion;
public final class ExceptionalChamberMotionTest {
    private static void check(boolean b,String label){if(!b)throw new AssertionError(label);}
    public static void main(String[] args){
        var idle=ExceptionalChamberMotion.frame(123,.5f,false);
        check(idle.equals(ExceptionalChamberMotion.frame(900,.1f,false)),"idle remains fixed");
        for(long tick=-240;tick<=480;tick++){
            var f=ExceptionalChamberMotion.frame(tick,.5f,true);
            check(f.crystalY()>=1.424f&&f.crystalY()<=1.576f,"bounded levitation");
            check(f.pulse()>=0&&f.pulse()<=1,"bounded pulse");
            check(f.lowerDegrees()==-f.upperDegrees(),"counter rotation");
            check(f.equals(ExceptionalChamberMotion.frame(tick+240,.5f,true)),"periodic phase");
        }
        System.out.println("PASS: exceptional chamber presentation motion and idle state");
    }
}
