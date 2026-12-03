package io.github.selii0z.pokelab.client;
/** Presentation only: shared colors and defensive pixel arithmetic. */
public enum UiStyle {
    RESEARCH(0x59c9d8),GENETICS(0x65c4ac),CHROMATIC(0xba92ea),
    PALEONTOLOGY(0xd5af76),BIOCHEMISTRY(0xe295b8),ENGINEERING(0xe5c46e),
    ECOLOGY(0x7cbe75),SECURITY(0x8fa9dc);
    public final int accent;
    UiStyle(int color){accent=0xff000000|color;}
    public static final int PANEL=0xff263f49,DISABLED=0xff243138,FOCUSED=0xff38545f,
        BORDER=0xff59727b,TEXT=0xffe6f1ef,MUTED=0xff9aabb2,TRACK=0xff40565d,ENERGY=0xffe5c46e;
    public static int fillWidth(int width,long value,long maximum){
        if(width<=0||maximum<=0||value<=0)return 0;
        if(value>=maximum)return width;
        return Math.max(0,Math.min(width,(int)Math.floor(width*(value/(double)maximum))));
    }
    public static int frameAccent(int theme){return switch(theme){case 1->CHROMATIC.accent;case 2->ENGINEERING.accent;case 3->ECOLOGY.accent;default->RESEARCH.accent;};}
}
