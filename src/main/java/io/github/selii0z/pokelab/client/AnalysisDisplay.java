package io.github.selii0z.pokelab.client;
import net.minecraft.client.gui.GuiGraphics;

/** Instrument graphics, drawn in the calling screen's coordinate space. */
final class AnalysisDisplay {
    private AnalysisDisplay(){}
    static void chamber(GuiGraphics g,int x,int y,int w,int h,int accent){
        g.fill(x,y,x+w,y+h,0xff3e5564);
        g.fill(x+1,y+1,x+w-1,y+h-1,0xff0a1924);
        for(int i=8;i<w-1;i+=8)g.fill(x+i,y+1,x+i+1,y+h-1,0xff142b38);
        for(int i=8;i<h-1;i+=8)g.fill(x+1,y+i,x+w-1,y+i+1,0xff142b38);
        int cx=x+w/2,cy=y+h/2;
        g.fill(cx-3,y+1,cx+3,y+2,accent);g.fill(cx-3,y+h-2,cx+3,y+h-1,accent);
        g.fill(x+1,cy-3,x+2,cy+3,accent);g.fill(x+w-2,cy-3,x+w-1,cy+3,accent);
    }
    static void egg(GuiGraphics g,int cx,int cy,int color){
        int[] widths={6,10,14,16,18,18,18,16,12,8};
        for(int i=0;i<widths.length;i++)g.fill(cx-widths[i]/2,cy-10+i*2,cx+widths[i]/2,cy-8+i*2,color);
        g.fill(cx-3,cy-6,cx+1,cy-2,0xff304c5c);
        g.fill(cx+3,cy+2,cx+6,cy+5,0xff304c5c);
        g.fill(cx-6,cy+4,cx-3,cy+7,0xff304c5c);
    }
    static void scan(GuiGraphics g,int x,int y,int w,int h,int progress,int accent){
        if(w<4||h<5)return;
        // Triangle wave driven by synchronized progress; no movement when the cycle pauses.
        int phase=Math.floorMod(progress,80);
        int step=phase<=40?phase:80-phase;
        int line=y+2+step*(h-5)/40;
        for(int d=-4;d<=4;d++){
            int py=line+d;
            if(py<=y||py>=y+h-1)continue;
            int color=d==0?accent:((32-6*Math.abs(d))<<24)|(accent&0xffffff);
            g.fill(x+1,py,x+w-1,py+1,color);
        }
        g.fill(x+2,line,x+5,line+1,0xffffffff);
    }
    static void stat(GuiGraphics g,int x,int y,int w,int value,int accent){
        int v=Math.max(0,Math.min(31,value));
        LabUi.bar(g,x,y,w,6,v,31,v==31?0xff79d8bc:accent);
        for(int i=1;i<4;i++){int p=x+w*i/4;g.fill(p,y,p+1,y+6,0xff13232e);}
    }
    static void budget(GuiGraphics g,int x,int y,int used,int accent){
        for(int i=0;i<3;i++){int p=x+i*11;g.fill(p,y,p+9,y+7,0xff405766);g.fill(p+1,y+1,p+8,y+6,i<used?accent:0xff0a1924);}
    }
}
