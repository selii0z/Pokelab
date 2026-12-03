import io.github.selii0z.pokelab.machine.PairFootprint;
public final class PairFootprintTest {
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        int n=0;
        for(int x=-48;x<=48;x++)for(int z=-48;z<=48;z++)
            for(int[] step:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){
                int xx=x+step[0],zz=z+step[1];
                boolean expected=(x>>4)==(xx>>4)&&(z>>4)==(zz>>4);
                check(PairFootprint.adjacentInChunk(x,z,xx,zz)==expected);
                check(PairFootprint.adjacentInChunk(xx,zz,x,z)==expected);
                n++;
            }
        check(!PairFootprint.adjacentInChunk(0,0,0,0));
        check(!PairFootprint.adjacentInChunk(0,0,1,1));
        check(!PairFootprint.adjacentInChunk(0,0,2,0));
        check(!PairFootprint.adjacentInChunk(Integer.MIN_VALUE,0,Integer.MAX_VALUE,0));
        check(!PairFootprint.adjacentInChunk(-1,0,0,0));
        check(PairFootprint.adjacentInChunk(-2,0,-1,0));
        System.out.println("PASS: "+n+" horizontal adjacent footprints, including negative chunk boundaries");
    }
}
