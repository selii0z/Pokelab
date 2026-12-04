package io.github.selii0z.pokelab.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.Locale;

/** Original display typeface. Only explicitly opted-in labels use it. */
final class LabTypography {
    private static final ResourceLocation FONT=ResourceLocation.fromNamespaceAndPath("pokelab","instrument");
    private LabTypography(){}
    private static Component styled(String value){
        return Component.literal(value).withStyle(style->style.withFont(FONT));
    }
    static void title(GuiGraphics g,Font font,Component value,int x,int y,int max,int color){
        String original=value.getString();
        Component display=styled(original.toUpperCase(Locale.ROOT));
        // Keep the entire name in narrow windows rather than force wide capital glyphs.
        if(font.width(display)>max){
            LabUi.text(g,font,value,x,y,max,color);
            return;
        }
        g.drawString(font,display,x,y,color,false);
    }
    static void readout(GuiGraphics g,Font font,Component value,int x,int y,int max,int color){
        Component display=styled(value.getString());
        if(font.width(display)>max){LabUi.text(g,font,value,x,y,max,color);return;}
        g.drawString(font,display,x,y,color,false);
    }
}
