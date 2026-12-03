import io.github.selii0z.pokelab.machine.SquareFootprint;
import java.util.HashSet;
public final class SquareFootprintTest {
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        int tested=0;
        for(int[] f:new int[][]{{0,-1},{1,0},{0,1},{-1,0}}){
            var parts=new HashSet<SquareFootprint.Offset>();
            for(int p=1;p<=4;p++)parts.add(SquareFootprint.offset(p,f[0],f[1]));
            check(parts.size()==4&&parts.contains(new SquareFootprint.Offset(0,0)));
            check(SquareFootprint.offset(2,f[0],f[1]).equals(new SquareFootprint.Offset(-f[1],f[0])));
            check(SquareFootprint.offset(3,f[0],f[1]).equals(new SquareFootprint.Offset(-f[0],-f[1])));
            for(int x=-32;x<=32;x++)for(int z=-32;z<=32;z++){
                boolean expected=true;
                for(var o:parts){
                    int xx=x+o.x(),zz=z+o.z();
                    expected&=(x>>4)==(xx>>4)&&(z>>4)==(zz>>4);
                    check(xx-o.x()==x&&zz-o.z()==z);
                }
                check(SquareFootprint.fitsChunk(x,z,f[0],f[1])==expected);tested++;
            }
        }
        check(!SquareFootprint.fitsChunk(Integer.MAX_VALUE,0,0,-1));
        check(!SquareFootprint.fitsChunk(Integer.MIN_VALUE,0,0,1));
        System.out.println("PASS: "+tested+" square footprints in four orientations");
    }
}
