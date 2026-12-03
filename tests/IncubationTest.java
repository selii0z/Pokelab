import io.github.selii0z.pokelab.incubation.IncubationMath;
public class IncubationTest {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("Check "+checks);}
    public static void main(String[] args){
        check(IncubationMath.step(false)==20);check(IncubationMath.step(true)==40);
        check(IncubationMath.remaining(19,20)==0);check(IncubationMath.remaining(41,40)==1);
        check(IncubationMath.remaining(-1,20)==0);check(IncubationMath.remaining(10,-1)==10);
        check(IncubationMath.restoreBoost(5000)==1200);check(IncubationMath.restoreBoost(-5)==0);
        int boost=1200;for(int i=0;i<120;i++)boost=IncubationMath.useBoost(boost);
        check(boost==0);check(IncubationMath.useBoost(0)==0);
        int time=6000;for(int i=0;i<300;i++)time=IncubationMath.remaining(time,IncubationMath.step(false));
        check(time==0);
        System.out.println("PASS: "+checks+" checks (incubation arithmetic)");
    }
}
