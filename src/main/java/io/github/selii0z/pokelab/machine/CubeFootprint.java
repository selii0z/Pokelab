package io.github.selii0z.pokelab.machine;
/** Parts 1..4 at floor level; 5..8 immediately above them. */
public final class CubeFootprint {
    public record Offset(int x,int y,int z){}
    private CubeFootprint(){}
    public static Offset offset(int part,int frontX,int frontZ){
        if(part<1||part>8)throw new IllegalArgumentException();
        var floor=SquareFootprint.offset((part-1)%4+1,frontX,frontZ);
        return new Offset(floor.x(),(part-1)/4,floor.z());
    }
}
