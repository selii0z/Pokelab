package io.github.selii0z.pokelab.machine;
/** Initial horizontal structures stay within a single chunk to avoid orphaning a half across unloaded chunks. */
public final class PairFootprint {
    private PairFootprint(){}
    public static boolean sameChunk(int x,int z,int otherX,int otherZ){
        return Math.floorDiv(x,16)==Math.floorDiv(otherX,16)&&Math.floorDiv(z,16)==Math.floorDiv(otherZ,16);
    }
    public static boolean adjacentInChunk(int x,int z,int otherX,int otherZ){
        return Math.abs((long)x-otherX)+Math.abs((long)z-otherZ)==1&&sameChunk(x,z,otherX,otherZ);
    }
}
