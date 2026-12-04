import io.github.selii0z.pokelab.chromatology.ExceptionalChamberFootprint;
import java.util.HashSet;

public final class ExceptionalChamberFootprintTest {
    private static void check(boolean value,String label){if(!value)throw new AssertionError(label);}
    public static void main(String[] args){
        for(int[] f:new int[][]{{0,-1},{1,0},{0,1},{-1,0}}){
            var positions=new HashSet<ExceptionalChamberFootprint.Offset>();
            int[] layers=new int[3];
            for(int part=1;part<=27;part++){
                var o=ExceptionalChamberFootprint.offset(part,f[0],f[1]);
                check(positions.add(o),"unique cell");
                check(o.y()>=0&&o.y()<3,"height");
                layers[o.y()]++;
                int right=-f[1]*o.x()+f[0]*o.z();
                int back=-f[0]*o.x()-f[1]*o.z();
                check(right>=-1&&right<=1&&back>=0&&back<=2,"relative coordinates");
                check(part==1+o.y()*9+back*3+right+1,"inverse part");
            }
            check(positions.size()==27&&layers[0]==9&&layers[1]==9&&layers[2]==9,"volume");
            check(ExceptionalChamberFootprint.offset(2,f[0],f[1]).equals(new ExceptionalChamberFootprint.Offset(0,0,0)),"controller");
            for(int x=-18;x<=18;x++)for(int z=-18;z<=18;z++){
                boolean expected=true;
                for(var o:positions)expected &= ((x+o.x())>>4)==(x>>4)&&((z+o.z())>>4)==(z>>4);
                check(ExceptionalChamberFootprint.fitsChunk(x,z,f[0],f[1])==expected,"chunk boundary");
            }
            for(int edge:new int[]{Integer.MIN_VALUE,Integer.MAX_VALUE})
                check(!ExceptionalChamberFootprint.fitsChunk(edge,edge,f[0],f[1]),"integer boundary");
        }
        for(int p:new int[]{0,28})try{ExceptionalChamberFootprint.offset(p,0,-1);throw new AssertionError("invalid part");}catch(IllegalArgumentException expected){}
        try{ExceptionalChamberFootprint.offset(2,1,1);throw new AssertionError("invalid orientation");}catch(IllegalArgumentException expected){}
        System.out.println("PASS: exceptional chamber 27 cells, controller, rotations and chunk boundaries");
    }
}
