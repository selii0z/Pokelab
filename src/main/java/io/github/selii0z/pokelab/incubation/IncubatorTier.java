package io.github.selii0z.pokelab.incubation;
/** Nominal speeds and FE cost per processed egg. Slot 1 remains the catalyst for MK-I save compatibility. */
public enum IncubatorTier {
    MK1(1,2,4,20,20000,80), MK2(3,4,6,30,60000,160), MK3(6,8,12,40,120000,320);
    public final int eggs,speed,boostSpeed,fePerTick,capacity,receive;
    IncubatorTier(int eggs,int speed,int boostSpeed,int fePerTick,int capacity,int receive){
        this.eggs=eggs;this.speed=speed;this.boostSpeed=boostSpeed;this.fePerTick=fePerTick;this.capacity=capacity;this.receive=receive;
    }
    public int eggSlot(int index){
        if(index<0||index>=eggs)throw new IndexOutOfBoundsException(index);
        return index==0?0:index+1;
    }
    public int cost(){return fePerTick*IncubationMath.STEP;}
    public int step(boolean boost){return IncubationMath.STEP*(boost?boostSpeed:speed);}
    public int totalCostPerTick(){return eggs*fePerTick;}
    public int nextIndex(int cursor,int offset){return Math.floorMod(Math.floorMod(cursor,eggs)+offset,eggs);}
    public static int lowWord(int value){return value&65535;}
    public static int highWord(int value){return (value>>>16)&65535;}
    public static int joinWords(int low,int high){return (low&65535)|((high&65535)<<16);}
}
