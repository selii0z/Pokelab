import io.github.selii0z.pokelab.energy.ChargeDisplay;
public final class ChargeDisplayTest {
    public static void main(String[] args){
        for(int cap:new int[]{1,2,100000,1000000,5000000,Integer.MAX_VALUE}){
            check(0,ChargeDisplay.band(0,cap));
            check(0,ChargeDisplay.band(-1,cap));
            check(5,ChargeDisplay.band(cap,cap));
            if(cap>1){check((int)((4L+cap-1)/cap),ChargeDisplay.band(1,cap));int last=0;
                for(int i=1;i<1000;i++){int v=(int)((long)cap*i/1000);int b=ChargeDisplay.band(v,cap);if(b<last||b>4)throw new AssertionError();last=b;}
            }
        }
        check(1,ChargeDisplay.band(25000,100000));check(2,ChargeDisplay.band(25001,100000));
        check(3,ChargeDisplay.band(50001,100000));check(4,ChargeDisplay.band(75001,100000));
        check(0,ChargeDisplay.band(100,0));System.out.println("PASS: battery charge band boundaries");
    }
    private static void check(int a,int b){if(a!=b)throw new AssertionError(a+" != "+b);}
}
