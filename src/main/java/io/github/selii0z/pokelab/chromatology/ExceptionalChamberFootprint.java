package io.github.selii0z.pokelab.chromatology;

/** 3x3x3 volume; part 2 is the front-centre controller at floor level. */
public final class ExceptionalChamberFootprint {
    public static final int PARTS=27, CONTROLLER=2;
    public record Offset(int x,int y,int z){}
    private ExceptionalChamberFootprint(){}
    public static Offset offset(int part,int frontX,int frontZ){
        if(part<1||part>PARTS||Math.abs((long)frontX)+Math.abs((long)frontZ)!=1)
            throw new IllegalArgumentException("Invalid chamber part or orientation");
        int cell=part-1, right=cell%3-1, back=(cell%9)/3, up=cell/9;
        return new Offset(-frontZ*right-frontX*back,up,frontX*right-frontZ*back);
    }
    public static boolean fitsChunk(int x,int z,int frontX,int frontZ){
        for(int p=1;p<=PARTS;p++){
            var o=offset(p,frontX,frontZ);
            long xx=(long)x+o.x(),zz=(long)z+o.z();
            if(Math.floorDiv(xx,16)!=(x>>4)||Math.floorDiv(zz,16)!=(z>>4))return false;
        }
        return true;
    }
}
