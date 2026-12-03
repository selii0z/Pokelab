package io.github.selii0z.pokelab.energy;
public enum BatteryTier {
    BASIC(100000,160), ADVANCED(1000000,640), INDUSTRIAL(5000000,1280);
    public final int capacity,transfer;
    BatteryTier(int capacity,int transfer){this.capacity=capacity;this.transfer=transfer;}
}
