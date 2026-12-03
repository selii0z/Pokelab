package io.github.selii0z.pokelab.automation;
/** Stable face indices: down, up, north, south, west, east. */
public final class AutomationConfig {
    public static final int OFF=0,INPUT=1,OUTPUT=2,FACES=6;
    public static final int IGNORE=0,HIGH=1,LOW=2;
    public static final int DEFAULT_FACES=0x556;
    private int faces=DEFAULT_FACES,redstone=IGNORE;
    public int faces(){return faces;}
    public int redstone(){return redstone;}
    public static int role(int mask,int index){
        if(index<0||index>=FACES)return OFF;
        int role=(mask>>>(index*2))&3;return role<=OUTPUT?role:OFF;
    }
    public int role(int index){return role(faces,index);}
    public void cycle(int index){
        if(index<0||index>=FACES)return;
        int shift=index*2;faces=(faces&~(3<<shift))|(((role(index)+1)%3)<<shift);
    }
    public void cycleRedstone(){redstone=(redstone+1)%3;}
    public void restore(int mask,int mode){
        faces=0;
        for(int i=0;i<FACES;i++)faces|=role(mask,i)<<(i*2);
        redstone=mode>=IGNORE&&mode<=LOW?mode:IGNORE;
    }
    public boolean permits(boolean powered){return redstone==IGNORE||redstone==HIGH&&powered||redstone==LOW&&!powered;}
    public int[] slots(boolean automatic,int face,int output){
        if(!automatic)return new int[0];
        return switch(role(face)){
            case INPUT->java.util.stream.IntStream.range(0,output).toArray();
            case OUTPUT->new int[]{output};
            default->new int[0];
        };
    }
}
