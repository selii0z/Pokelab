import io.github.selii0z.pokelab.machine.CubeFootprint;
import io.github.selii0z.pokelab.machine.SquareFootprint;
import java.util.HashSet;
public final class CubeFootprintTest {
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        int tested=0;
        for(int[] f:new int[][]{{0,-1},{1,0},{0,1},{-1,0}}){
            var parts=new HashSet<CubeFootprint.Offset>();
            for(int p=1;p<=8;p++){
                var o=CubeFootprint.offset(p,f[0],f[1]);parts.add(o);
                var floor=SquareFootprint.offset((p-1)%4+1,f[0],f[1]);
                check(o.x()==floor.x()&&o.z()==floor.z()&&o.y()==(p-1)/4);
            }
            check(parts.size()==8&&parts.contains(new CubeFootprint.Offset(0,0,0)));
            check(parts.contains(new CubeFootprint.Offset(0,1,0)));
            for(int x=-17;x<=17;x++)for(int z=-17;z<=17;z++)for(int y=-64;y<320;y+=383){
                boolean fits=true;
                for(var o:parts){
                    int xx=x+o.x(),yy=y+o.y(),zz=z+o.z();
                    fits&=(x>>4)==(xx>>4)&&(z>>4)==(zz>>4);
                    check(xx-o.x()==x&&yy-o.y()==y&&zz-o.z()==z);
                }
                check(SquareFootprint.fitsChunk(x,z,f[0],f[1])==fits);tested++;
            }
        }
        for(int p:new int[]{0,9}){try{CubeFootprint.offset(p,0,-1);throw new AssertionError();}catch(IllegalArgumentException expected){}}
        System.out.println("PASS: "+tested+" cube footprint/orientation cases; no world simulation");
    }
}
