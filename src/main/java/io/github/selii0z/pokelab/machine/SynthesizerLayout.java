package io.github.selii0z.pokelab.machine;
/** Shared slot geometry: both server menu and client screen use the same positions. */
public final class SynthesizerLayout {
    public static final int WIDTH=336,HEIGHT=250;
    private SynthesizerLayout(){}
    public static int machineX(int i){return i<3?16+32*i:i==8?162:49+18*(i-3);}
    public static int machineY(int i){return i<3||i==8?51:130;}
    public static int playerX(int i){return 16+(i%9)*18;}
    public static int playerY(int i){return i<27?172+(i/9)*18:228;}
}
