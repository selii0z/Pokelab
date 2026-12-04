package io.github.selii0z.pokelab.energy;
/** Visual charge bands only: empty, four partial bands, exactly full. */
public final class ChargeDisplay {
    private ChargeDisplay(){}
    public static int band(int stored,int capacity){
        if(capacity<=0||stored<=0)return 0;
        if(stored>=capacity)return 5;
        return (int)(((long)stored*4+capacity-1)/capacity);
    }
}
