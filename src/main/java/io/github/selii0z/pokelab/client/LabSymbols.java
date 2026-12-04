package io.github.selii0z.pokelab.client;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
/** High-resolution antialiased line art for the scientific desktop. */
final class LabSymbols {
    private static final ResourceLocation ATLAS=ResourceLocation.fromNamespaceAndPath("pokelab","textures/gui/lab_symbols.png");
    private LabSymbols(){}
    static void draw(GuiGraphics g,int index,int x,int y,int size,int color){
        if(index<0||index>=12||size<=0)return;
        g.setColor(((color>>>16)&255)/255f,((color>>>8)&255)/255f,(color&255)/255f,1f);
        try{
            g.blit(ATLAS,x,y,size,size,(index%4)*32f,(index/4)*32f,32,32,128,96);
        }finally{g.setColor(1f,1f,1f,1f);}
    }
}
