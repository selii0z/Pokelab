package io.github.selii0z.pokelab.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Use the same native font and width calculation for all scientific text. */
final class LabTypography {
    private LabTypography(){}
    static void title(GuiGraphics g,Font font,Component value,int x,int y,int max,int color){
        LabUi.text(g,font,value,x,y,max,color);
    }
    static void readout(GuiGraphics g,Font font,Component value,int x,int y,int max,int color){
        LabUi.text(g,font,value,x,y,max,color);
    }
}
