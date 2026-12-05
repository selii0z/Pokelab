package io.github.selii0z.pokelab.client;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Local typography only; vanilla and other mods keep their own fonts. */
final class LabTypography {
    private static final ResourceLocation FONT=ResourceLocation.fromNamespaceAndPath("pokelab","modern");
    private LabTypography(){}
    static Component styled(Component value){return value.copy().withStyle(s->s.withFont(FONT));}
    static int width(Font font,String text){return font.width(styled(Component.literal(text)));}
    static String truncate(Font font,String value,int max){
        int end=value.length();
        while(end>0&&width(font,value.substring(0,end))>Math.max(0,max))end=value.offsetByCodePoints(end,-1);
        return value.substring(0,end);
    }
    static void draw(GuiGraphics g,Font font,String value,int x,int y,int color,boolean shadow){draw(g,font,Component.literal(value),x,y,color,shadow);}
    static void draw(GuiGraphics g,Font font,Component value,int x,int y,int color,boolean shadow){g.drawString(font,styled(value),x,y,color,shadow);}
    static void center(GuiGraphics g,Font font,Component value,int x,int y,int color){
        Component text=styled(value);g.drawString(font,text,x-font.width(text)/2,y,color,false);
    }
    static void fitLeft(GuiGraphics g,Font font,Component value,int x,int y,int max,int color,float nominal){
        if(max<=0)return;
        Component text=styled(value);float scale=Math.min(nominal,max/(float)Math.max(1,font.width(text)));
        g.pose().pushPose();
        try{g.pose().translate(x,y,0);g.pose().scale(scale,scale,1);g.drawString(font,text,0,0,color,false);}
        finally{g.pose().popPose();}
    }
    static void title(GuiGraphics g,Font font,Component value,int x,int y,int max,int color){fitLeft(g,font,value,x,y,max,color,1.08f);}
    static void readout(GuiGraphics g,Font font,Component value,int x,int y,int max,int color){fitLeft(g,font,value,x,y,max,color,1f);}
}
