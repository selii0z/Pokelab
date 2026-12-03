package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.energy.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class ControllerScreen extends AbstractContainerScreen<ControllerMenu>{
    private Button prev,next;
    public ControllerScreen(ControllerMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=340;imageHeight=252;}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void init(){
        super.init();prev=addRenderableWidget(Button.builder(Component.translatable("pokelab.journal.previous"),b->send(0)).bounds(leftPos+10,topPos+226,70,20).build());
        next=addRenderableWidget(Button.builder(Component.translatable("pokelab.journal.next"),b->send(1)).bounds(leftPos+260,topPos+226,70,20).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){if(prev!=null){prev.active=menu.page()>0;next.active=menu.page()+1<MonitorMath.pages(menu.count());}super.render(g,mx,my,dt);renderTooltip(g,mx,my);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;g.fill(x,y,x+340,y+252,0xff293a43);g.fill(x+2,y+2,x+338,y+250,0xff11262d);
        g.fill(x+10,y+23,x+330,y+65,0xff203740);g.fill(x+15,y+39,x+325,y+45,0xff405361);
        g.fill(x+15,y+39,x+15+310*MonitorMath.percent(menu.stored(),menu.capacity())/100,y+45,0xff65c4ac);
        for(int i=0;i<MonitorMath.ROWS;i++){int sy=y+91+i*20;g.fill(x+10,sy,x+330,sy+19,i%2==0?0xff203740:0xff19333b);
            g.fill(x+155,sy+12,x+243,sy+16,0xff405361);g.fill(x+155,sy+12,x+155+88*MonitorMath.percent(menu.stored(i),menu.capacity(i))/100,sy+16,MonitorMath.low(menu.stored(i),menu.capacity(i))?0xffe6c46a:0xff65c4ac);}
    }
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    private String rate(int n){return n<0?"—":String.format(java.util.Locale.ROOT,"%.1f FE/t",n/10.0);}
    private void line(GuiGraphics g,String value,int x,int y,int color,int max){g.drawString(font,font.plainSubstrByWidth(value,max),x,y,color,false);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        line(g,title.getString(),10,9,0xffd6eeea,320);
        line(g,tr("pokelab.controller.reserve",menu.stored(),menu.capacity()),15,28,0xffdceeea,310);
        line(g,tr("pokelab.controller.production",rate(menu.production())),15,50,0xff78d8ba,150);line(g,tr("pokelab.controller.consumption",rate(menu.consumption())),175,50,0xffe6c46a,150);
        line(g,tr("pokelab.controller.network",menu.count(),menu.cables()),10,70,0xffa5d6cb,320);
        line(g,tr("pokelab.controller.alerts",menu.active(),menu.paused(),menu.low()),10,80,0xffe6c46a,320);
        for(int i=0;i<MonitorMath.ROWS;i++){
            String name=menu.name(i);if(name.isEmpty())continue;int y=94+i*20;
            line(g,tr("block.pokelab."+name),15,y,0xffdceeea,138);
            line(g,menu.dx(i)+","+menu.dy(i)+","+menu.dz(i),15,y+9,0xff9ec6c5,138);
            line(g,menu.stored(i)+"/"+menu.capacity(i),155,y,0xffdceeea,88);
            int status=menu.status(i);line(g,tr("pokelab.controller.status."+status),250,y, status==1?0xff78d8ba:status==2?0xffe6c46a:0xff9ec6c5,77);
        }
        if(menu.count()==0)line(g,tr("pokelab.controller.empty"),15,94,0xffa5d6cb,310);
        line(g,tr(menu.flags()!=0?"pokelab.controller.partial":"pokelab.controller.note"),10,214,0xffa5d6cb,320);
        g.drawCenteredString(font,Component.literal(tr("pokelab.journal.page",menu.page()+1,MonitorMath.pages(menu.count()))),170,232,0xffc7e9df);
    }
}
