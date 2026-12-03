package io.github.selii0z.pokelab.machine;
/** Parts 1..4: front-left anchor, front-right, rear-left, rear-right. */
public final class SquareFootprint {
    public record Offset(int x,int z){}
    private SquareFootprint(){}
    public static Offset offset(int part,int frontX,int frontZ){
        if(part<1||part>4||Math.abs((long)frontX)+Math.abs((long)frontZ)!=1)throw new IllegalArgumentException();
        int right=(part-1)&1,back=(part-1)>>1;
        return new Offset(-frontZ*right-frontX*back,frontX*right-frontZ*back);
    }
    public static boolean fitsChunk(int x,int z,int frontX,int frontZ){
        for(int p=2;p<=4;p++){
            Offset o=offset(p,frontX,frontZ);
            long xx=(long)x+o.x(),zz=(long)z+o.z();
            if(xx<Integer.MIN_VALUE||xx>Integer.MAX_VALUE||zz<Integer.MIN_VALUE||zz>Integer.MAX_VALUE||
               !PairFootprint.sameChunk(x,z,(int)xx,(int)zz))return false;
        }
        return true;
    }
}
