package io.github.selii0z.pokelab.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
/** Rendering helpers only. Button input, focus, narration and callbacks remain vanilla. */
public final class LabUi {
    private LabUi(){}
    /** Chamfered metal chassis with inset graphite, light rails and corner hardware. */
    public static void frame(GuiGraphics g,int x,int y,int w,int h,int accent){
        if(w<24||h<24)return;
        g.fill(x+5,y,x+w-5,y+1,0xff8194a1);
        g.fill(x,y+5,x+1,y+h-5,0xff738693);
        g.fill(x+5,y+h-1,x+w-5,y+h,0xff25333f);
        g.fill(x+w-1,y+5,x+w,y+h-5,0xff25333f);
        for(int i=1;i<=4;i++){
            g.fill(x+5-i,y+i,x+6-i,y+i+1,0xff8395a3);
            g.fill(x+w-6+i,y+i,x+w-5+i,y+i+1,0xff8395a3);
            g.fill(x+5-i,y+h-1-i,x+6-i,y+h-i,0xff4b606d);
            g.fill(x+w-6+i,y+h-1-i,x+w-5+i,y+h-i,0xff4b606d);
        }
        g.fill(x+7,y+2,x+29,y+3,accent);
        g.fill(x+w-29,y+h-3,x+w-7,y+h-2,accent);
        g.fill(x+2,y+h-16,x+3,y+h-7,UiStyle.ENERGY);
        g.fill(x+w-3,y+7,x+w-2,y+16,UiStyle.ENERGY);
    }
    public static void housing(GuiGraphics g,int x,int y,int w,int h,int accent){
        housing(g,x,y,w,h,accent,26);
    }
    public static void housing(GuiGraphics g,int x,int y,int w,int h,int accent,int header){
        housing(g,x,y,w,h,accent,header,UiStyle.HEADER,UiStyle.BODY);
    }
    public static void housing(GuiGraphics g,int x,int y,int w,int h,int accent,int header,int top,int bottom){
        g.fill(x,y,x+w,y+h,0xff080e15);
        surface(g,x,y,w,h,0xff596b7a,0xff485c6b,0xff202e3a);
        g.fillGradient(x+3,y+3,x+w-3,y+h-3,top,bottom);
        g.fillGradient(x+4,y+4,x+w-4,y+header,tint(accent,top,12),top);
        g.fill(x+4,y+header-1,x+w-4,y+header,0xff496575);
        g.fill(x+5,y+header-1,x+33,y+header,accent);
        frame(g,x,y,w,h,accent);
    }
    public static void panel(GuiGraphics g,int x,int y,int w,int h,int accent){
        surface(g,x,y,w,h,0xff496270,tint(accent,UiStyle.PANEL,7),UiStyle.BODY);
        if(w>=12&&h>=8){
            g.fill(x+3,y+1,x+Math.min(18,w-3),y+2,accent);
            g.fill(x+1,y+3,x+2,y+Math.min(13,h-3),accent);
            g.fill(x+3,y+h-2,x+w-3,y+h-1,0xff233a48);
        }
    }
    public static void socket(GuiGraphics g,int x,int y,int accent){
        surface(g,x-1,y-1,18,18,0xff46616e,0xff07121c,0xff132431);
        g.fill(x+2,y+15,x+14,y+16,accent);
        g.fill(x+2,y,x+14,y+1,0xff192f3c);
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
        if(h>=4&&w>=5){
            surface(g,x,y,w,h,0xff59727f,0xff07131c,0xff172832);
            int n=UiStyle.fillWidth(w-2,value,maximum);
            if(n>0){g.fillGradient(x+1,y+1,x+1+n,y+h-1,tint(0xffffffff,color,27),color);}
        }else{
            int n=UiStyle.fillWidth(w,value,maximum);
            if(n>0)g.fill(x,y,x+n,y+h,color);
        }
    }
    /** Stepped bevel in native GUI pixels. Keep all drawing inside widget bounds. */
    public static void surface(GuiGraphics g,int x,int y,int w,int h,int edge,int top,int bottom){
        if(w<6||h<6){g.fill(x,y,x+w,y+h,edge);return;}
        g.fill(x+2,y,x+w-2,y+h,edge);
        g.fill(x,y+2,x+w,y+h-2,edge);
        g.fill(x+1,y+1,x+w-1,y+h-1,edge);
        g.fillGradient(x+2,y+1,x+w-2,y+h-1,top,bottom);
        g.fillGradient(x+1,y+2,x+2,y+h-2,top,bottom);
        g.fillGradient(x+w-2,y+2,x+w-1,y+h-2,top,bottom);
        g.fill(x+3,y+1,x+w-3,y+2,tint(0xffffffff,edge,16));
        g.fill(x+3,y+h-2,x+w-3,y+h-1,tint(0xff000000,edge,35));
    }
    /** Centered full label; shrink only when localization needs more space. */
    public static void fitted(GuiGraphics g,net.minecraft.client.gui.Font font,Component name,int cx,int y,int max,int color,float nominal){
        String text=name.getString();int width=Math.max(1,font.width(text));
        float scale=Math.min(nominal,max/(float)width);
        g.pose().pushPose();
        try{
            g.pose().translate(cx,y,0);
            g.pose().scale(scale,scale,1);
            g.drawString(font,text,-width/2,0,color,false);
        }finally{g.pose().popPose();}
    }
    private static int tint(int color,int base,int amount){
        int r=(((color>>16)&255)*amount+((base>>16)&255)*(100-amount))/100;
        int g=(((color>>8)&255)*amount+((base>>8)&255)*(100-amount))/100;
        int b=((color&255)*amount+(base&255)*(100-amount))/100;
        return 0xff000000|(r<<16)|(g<<8)|b;
    }
    /** Lab desktop tiles: chamfer, corner light, icon and readable status. */
    public static Button application(int x,int y,int w,int h,Component name,Component status,int glyph,int accent,Button.OnPress press){
        return new Button(x,y,w,h,name,press,supplier->supplier.get()){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float delta){
                boolean focus=active&&isHoveredOrFocused();
                int a=active?accent:0xff89959e;
                int x=getX(),y=getY(),cx=x+w/2;
                surface(g,x,y,w,h,focus?a:0xff49616e,tint(a,UiStyle.PANEL,focus?28:10),UiStyle.BODY);
                g.fill(x+3,y+1,x+13,y+2,a);
                g.fill(x+1,y+3,x+2,y+9,a);
                int icon=16;
                LabSymbols.draw(g,glyph,cx-icon/2,y+2,icon,a);
                var font=Minecraft.getInstance().font;
                fitted(g,font,getMessage(),cx,y+20,w-5,active?UiStyle.TEXT:UiStyle.MUTED,1f);
                fitted(g,font,active?status:Component.translatable("pokelab.os.locked"),cx,y+29,w-8,active?UiStyle.READY:UiStyle.MUTED,.72f);
            }
        };
    }
    public static Button navigation(int x,int y,int w,int h,Component name,int glyph,int accent,Button.OnPress press){
        return new Button(x,y,w,h,name,press,supplier->supplier.get()){
            @Override protected void renderWidget(GuiGraphics g,int mx,int my,float delta){
                int a=active?accent:UiStyle.MUTED;
                boolean focus=active&&isHoveredOrFocused();
                surface(g,getX(),getY(),w,h,focus?a:0xff334954,focus?tint(a,UiStyle.PANEL,25):UiStyle.PANEL,UiStyle.BODY);
                LabSymbols.draw(g,glyph,getX()+3,getY()+2,10,a);
                fitted(g,Minecraft.getInstance().font,getMessage(),getX()+14+(w-16)/2,getY()+3,w-17,active?UiStyle.TEXT:UiStyle.MUTED,.85f);
            }
        };
    }
    /** Consistent section stripe, small icon and fitted caption inside a 15px header. */
    public static void section(GuiGraphics g,net.minecraft.client.gui.Font font,int x,int y,int w,Component label,int glyph,int accent){
        surface(g,x,y,w,15,0xff3d5969,tint(accent,UiStyle.HEADER,10),UiStyle.BODY);
        LabSymbols.draw(g,glyph,x+3,y+2,11,accent);
        fitted(g,font,label,x+17+(w-20)/2,y+4,w-20,UiStyle.TEXT,.88f);
    }
    /** A compact status lozenge with a lamp. Never changes the machine state. */
    public static void indicator(GuiGraphics g,net.minecraft.client.gui.Font font,int x,int y,int w,Component label,int color){
        surface(g,x,y,w,13,tint(color,UiStyle.BODY,50),tint(color,UiStyle.BODY,12),UiStyle.BODY);
        g.fill(x+4,y+4,x+8,y+8,color);
        fitted(g,font,label,x+12+(w-15)/2,y+3,w-15,color,.85f);
    }
    /** Dark instrument display, with a large fitted numeric value. */
    public static void metric(GuiGraphics g,net.minecraft.client.gui.Font font,int x,int y,int w,int h,Component label,Component value,int accent){
        surface(g,x,y,w,h,0xff476373,0xff10212d,0xff091620);
        g.fill(x+4,y+3,x+5,y+h-3,accent);
        text(g,font,label,x+8,y+4,w-12,UiStyle.MUTED);
        fitted(g,font,value,x+w/2,y+16,w-12,accent,1.35f);
    }
    /** Read-only item preview. The normal inventory slots keep their native input coordinates. */
    public static void itemPreview(GuiGraphics g,net.minecraft.world.item.ItemStack stack,int x,int y,int size,int accent){
        surface(g,x,y,size,size,0xff476373,0xff0a1823,0xff132c3b);
        for(int i=6;i<size-1;i+=6){
            g.fill(x+i,y+2,x+i+1,y+size-2,0xff193440);
            g.fill(x+2,y+i,x+size-2,y+i+1,0xff193440);
        }
        g.fill(x+2,y+2,x+10,y+3,accent);
        g.fill(x+size-10,y+size-3,x+size-2,y+size-2,accent);
        if(!stack.isEmpty()){
            float scale=Math.max(1f,(size-10)/16f);
            g.pose().pushPose();
            try{
                g.pose().translate(x+(size-16*scale)/2f,y+(size-16*scale)/2f,0);
                g.pose().scale(scale,scale,1);
                g.renderItem(stack,0,0);
            }finally{g.pose().popPose();}
        }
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
            if(active){g.fill(x+3,y+1,x+Math.min(w-3,focused?w-3:16),y+2,style.accent);g.fill(x+1,y+3,x+2,y+h-3,style.accent);}
            // Vanilla scrolling label preserves long translations and keyboard narration.
            renderScrollingString(g,Minecraft.getInstance().font,4,active?UiStyle.TEXT:UiStyle.MUTED);
        }
    }
}
