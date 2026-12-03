package io.github.selii0z.pokelab.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
/** Rendering helpers only. Button input, focus, narration and callbacks remain vanilla. */
public final class LabUi {
    private LabUi(){}
    public static void frame(GuiGraphics g,int x,int y,int w,int h,int accent){
        if(w<24||h<24)return;
        // Only the two-pixel outside border: never intersects inventory slots or controls.
        g.fill(x,y,x+18,y+1,accent);g.fill(x,y,x+1,y+10,accent);
        g.fill(x+w-18,y,x+w,y+1,accent);g.fill(x+w-1,y,x+w,y+10,accent);
        g.fill(x,y+h-1,x+18,y+h,accent);g.fill(x,y+h-10,x+1,y+h,accent);
        g.fill(x+w-18,y+h-1,x+w,y+h,accent);g.fill(x+w-1,y+h-10,x+w,y+h,accent);
    }
    public static void bar(GuiGraphics g,int x,int y,int w,int h,long value,long maximum,int color){
        if(w<=0||h<=0)return;
        g.fill(x,y,x+w,y+h,UiStyle.TRACK);
        int n=UiStyle.fillWidth(w,value,maximum);
        if(n>0){g.fill(x,y,x+n,y+h,color);if(h>=4)g.fill(x,y,x+n,y+1,0x55ffffff);}
    }
    public static Builder button(UiStyle style,Component text,Button.OnPress press){return new Builder(style,text,press);}
    public static final class Builder{
        private final UiStyle style;private final Component text;private final Button.OnPress press;
        private int x,y,w=150,h=20;
        private Builder(UiStyle style,Component text,Button.OnPress press){this.style=style;this.text=text;this.press=press;}
        public Builder bounds(int x,int y,int w,int h){this.x=x;this.y=y;this.w=w;this.h=h;return this;}
        public Button build(){return new ScientificButton(x,y,w,h,text,press,style);}
    }
    private static final class ScientificButton extends Button {
        private final UiStyle style;
        private ScientificButton(int x,int y,int w,int h,Component text,OnPress press,UiStyle style){
            super(x,y,w,h,text,press,supplier->supplier.get());this.style=style;
        }
        @Override public void playDownSound(net.minecraft.client.sounds.SoundManager handler){
            handler.play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(io.github.selii0z.pokelab.sound.LabSounds.CLICK.get(),1.35f));
        }
        @Override protected void renderWidget(GuiGraphics g,int mouseX,int mouseY,float delta){
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();
            boolean focused=active&&isHoveredOrFocused();
            g.fill(x,y,x+w,y+h,focused?style.accent:active?UiStyle.BORDER:0xff43525a);
            g.fill(x+1,y+1,x+w-1,y+h-1,!active?UiStyle.DISABLED:focused?UiStyle.FOCUSED:UiStyle.PANEL);
            if(active)g.fill(x+2,y+h-3,x+w-2,y+h-2,style.accent);
            // Vanilla scrolling label preserves long translations and keyboard narration.
            renderScrollingString(g,Minecraft.getInstance().font,4,active?UiStyle.TEXT:UiStyle.MUTED);
        }
    }
}
