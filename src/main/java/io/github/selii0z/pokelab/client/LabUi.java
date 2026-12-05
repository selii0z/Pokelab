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
    /** Dark instrument housing; local coordinates are translated by each screen. */
    public static void housing(GuiGraphics g,int x,int y,int w,int h,int accent){
        housing(g,x,y,w,h,accent,26);
    }
    public static void housing(GuiGraphics g,int x,int y,int w,int h,int accent,int header){
        g.fill(x,y,x+w,y+h,0xff08131a);
        g.fill(x+1,y+1,x+w-1,y+h-1,0xff334a54);
        g.fillGradient(x+3,y+3,x+w-3,y+h-3,0xff182733,0xff101c27);
        g.fillGradient(x+4,y+4,x+w-4,y+header,0xff28404f,0xff1b2b38);
        g.fill(x+4,y+header-1,x+w-4,y+header,0xff354c59);
        g.fill(x+5,y+header-1,x+33,y+header,accent);
        frame(g,x,y,w,h,accent);
    }
    public static void panel(GuiGraphics g,int x,int y,int w,int h,int accent){
        g.fill(x,y,x+w,y+h,0xff344653);
        g.fillGradient(x+1,y+1,x+w-1,y+h-1,0xff1c2d39,0xff16232e);
        g.fill(x+1,y+2,x+2,y+Math.min(18,h-2),accent);
    }
    public static void socket(GuiGraphics g,int x,int y,int accent){
        g.fill(x-1,y-1,x+17,y+17,0xff354d5c);
        g.fillGradient(x,y,x+16,y+16,0xff0b1722,0xff14232e);
        g.fill(x+1,y+15,x+15,y+16,accent);
    }
    public static void text(GuiGraphics g,net.minecraft.client.gui.Font font,Component value,int x,int y,int max,int color){
        g.drawString(font,font.plainSubstrByWidth(value.getString(),Math.max(0,max)),x,y,color,false);
    }
    public static void heading(GuiGraphics g,net.minecraft.client.gui.Font font,Component value,int x,int y,int max,int color){
        LabTypography.title(g,font,value,x,y,max,color);
    }
    public static void readout(GuiGraphics g,net.minecraft.client.gui.Font font,Component value,int x,int y,int max,int color){
        LabTypography.readout(g,font,value,x,y,max,color);
    }
    public static void centered(GuiGraphics g,net.minecraft.client.gui.Font font,Component value,int x,int y,int max,int color){
        String s=font.plainSubstrByWidth(value.getString(),Math.max(0,max));g.drawString(font,s,x-font.width(s)/2,y,color,false);
    }
    public static String amount(long value){
        return String.format(java.util.Locale.ROOT,"%,d",value).replace(',', ' ');
    }
    public static Component energy(long current,long capacity){
        return Component.literal(amount(current)+" / "+amount(capacity)+" FE");
    }
    public static void bar(GuiGraphics g,int x,int y,int w,int h,long value,long maximum,int color){
        if(w<=0||h<=0)return;
        g.fill(x,y,x+w,y+h,UiStyle.TRACK);
        int n=UiStyle.fillWidth(w,value,maximum);
        if(n>0){g.fill(x,y,x+n,y+h,color);if(h>=4)g.fill(x,y,x+n,y+1,0x55ffffff);}
    }
    /** Chamfered corners and a single subtle outline at native GUI scale. */
    public static void surface(GuiGraphics g,int x,int y,int w,int h,int edge,int top,int bottom){
        if(w<6||h<6){g.fill(x,y,x+w,y+h,edge);return;}
        g.fill(x+2,y,x+w-2,y+h,edge);
        g.fill(x,y+2,x+w,y+h-2,edge);
        g.fill(x+1,y+1,x+w-1,y+h-1,edge);
        g.fillGradient(x+2,y+1,x+w-2,y+h-1,top,bottom);
        g.fillGradient(x+1,y+2,x+2,y+h-2,top,bottom);
        g.fillGradient(x+w-2,y+2,x+w-1,y+h-2,top,bottom);
    }
    /** Whole-tile button: icon and status are part of the actual interactive widget. */
    public static Button application(int x,int y,int w,int h,Component name,Component status,int glyph,int accent,Button.OnPress press){
        return new Button(x,y,w,h,name,press,supplier->supplier.get()){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float delta){
                boolean focus=active&&isHoveredOrFocused();
                int a=active?accent:0xff87949c;
                int x=getX(),y=getY();
                // One subtle shadow, low-contrast borders, larger color-coded symbols.
                surface(g,x,y+1,w,h,0xff0a131a,0xff0a131a,0xff0a131a);
                surface(g,x,y,w,h,focus?a:active?0xff344957:0xff293a45,
                    focus?0xff344c5b:active?0xff263c49:0xff1d2c37,
                    focus?0xff263c49:active?0xff1b2c37:0xff17232d);
                g.fill(x+3,y+5,x+4,y+h-5,a);
                surface(g,x+7,y+6,25,h-12,0xff293f4c,0xff172b36,0xff14212b);
                LabSymbols.draw(g,glyph,x+9,y+7,21,a);
                var font=Minecraft.getInstance().font;
                LabUi.heading(g,font,getMessage(),x+36,y+6,w-40,active?UiStyle.TEXT:0xffa4b1b8);
                g.fill(x+36,y+22,x+39,y+25,a);
                LabUi.text(g,font,active?status:Component.translatable("pokelab.os.locked"),x+42,y+20,w-46,active?0xffa5bcc5:0xff87949c);
            }
        };
    }
    public static void hint(Button button,String key){
        button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable(key)));
    }
    public static void status(GuiGraphics g,net.minecraft.client.gui.Font font,int x,int y,int w,MachineIndicator state){
        int color=state.color;
        g.fill(x,y+1,x+6,y+7,0xff0a161f);
        if(state==MachineIndicator.ACTIVE){
            int alpha=32+(int)(24*(1+Math.cos((net.minecraft.Util.getMillis()%1600)*Math.PI*2/1600.0)));
            g.fill(x-1,y,x+7,y+8,(alpha<<24)|(color&0xffffff));
        }
        g.fill(x+1,y+2,x+5,y+6,color);
        text(g,font,Component.translatable("pokelab.ui.state."+state.key),x+10,y,w-10,color);
    }
    public static Builder button(UiStyle style,Component text,Button.OnPress press){return new Builder(style,text,press);}
    public static final class Builder{
        private final UiStyle style;private final Component text;private final Button.OnPress press;
        private int x,y,w=150,h=20;private boolean tab;
        private Builder(UiStyle style,Component text,Button.OnPress press){this.style=style;this.text=text;this.press=press;}
        public Builder bounds(int x,int y,int w,int h){this.x=x;this.y=y;this.w=w;this.h=h;return this;}
        public Builder tab(){tab=true;return this;}
        public Button build(){Button b=new ScientificButton(x,y,w,h,text,press,style,tab);if(!text.getString().isBlank())b.setTooltip(net.minecraft.client.gui.components.Tooltip.create(text));return b;}
    }
    private static final class ScientificButton extends Button {
        private final UiStyle style;private final boolean tab;
        private ScientificButton(int x,int y,int w,int h,Component text,OnPress press,UiStyle style,boolean tab){
            super(x,y,w,h,text,press,supplier->supplier.get());this.style=style;this.tab=tab;
        }
        @Override public void playDownSound(net.minecraft.client.sounds.SoundManager handler){
            handler.play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(io.github.selii0z.pokelab.sound.LabSounds.CLICK.get(),1.35f));
        }
        @Override protected void renderWidget(GuiGraphics g,int mouseX,int mouseY,float delta){
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();
            boolean focused=active&&isHoveredOrFocused();
            if(tab){
                boolean selected=!active;
                surface(g,x,y,w,h,selected?style.accent:focused?0xff64808f:0xff354956,selected?0xff304c5a:0xff202f3b,selected?0xff253b49:0xff192733);
                if(selected)g.fill(x+3,y+h-3,x+w-3,y+h-1,style.accent);
                renderScrollingString(g,Minecraft.getInstance().font,4,selected||focused?UiStyle.TEXT:UiStyle.MUTED);
                return;
            }
            surface(g,x,y,w,h,focused?style.accent:active?0xff4b626e:0xff384753,!active?0xff26323c:focused?0xff3a5161:0xff2d414f,!active?0xff1d2831:focused?0xff293c49:0xff23313d);
            if(active)g.fill(x+3,y+h-3,x+Math.min(w-3,focused?w-3:19),y+h-2,style.accent);
            // Vanilla scrolling label preserves long translations and keyboard narration.
            renderScrollingString(g,Minecraft.getInstance().font,4,active?UiStyle.TEXT:UiStyle.MUTED);
        }
    }
}
