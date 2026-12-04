package io.github.selii0z.pokelab.chromatology;

/** Client presentation only. No FE or production effects. */
public final class ExceptionalChamberMotion {
    private ExceptionalChamberMotion(){}
    public record Frame(float crystalY,float crystalDegrees,float lowerDegrees,float upperDegrees,float pulse){}
    public static Frame frame(long tick,float partial,int mode){
        if(mode!=ExceptionalChamberVisual.WORKING)return frame(tick,partial,ExceptionalChamberVisual.moving(mode));
        double t=Math.floorMod(tick,240L)+Math.clamp(partial,0f,1f);
        double phase=t*Math.PI/120;
        return new Frame((float)(1.5+.11*Math.sin(phase*4)),(float)(t*3),
            (float)(t*6),(float)(-t*6),(float)(.5+.5*Math.sin(phase*8)));
    }
    public static Frame frame(long tick,float partial,boolean powered){
        if(!powered)return new Frame(1.5f,0,0,0,0);
        double t=Math.floorMod(tick,240L)+Math.clamp(partial,0f,1f);
        double phase=t*Math.PI/120;
        return new Frame((float)(1.5+.075*Math.sin(phase*2)),(float)(t*1.5),
                (float)(t*3),(float)(-t*3),(float)(.5+.5*Math.sin(phase*4)));
    }
}
