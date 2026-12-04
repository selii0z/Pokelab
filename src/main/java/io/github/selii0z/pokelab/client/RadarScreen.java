package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.ecology.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class RadarScreen extends AbstractContainerScreen<RadarMenu> {
    private static final int CX=87,CY=106,R=63;
    private static final net.minecraft.resources.ResourceLocation SWEEP=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("pokelab","textures/gui/radar_sweep.png");
    private static final long SWEEP_PERIOD=6000L;
    private Button toggle,next,zoom;
    private boolean local=true;
    private int selectedId;
    private int selected(){for(int i=0;i<menu.count();i++)if(menu.id(i)==selectedId)return i;selectedId=menu.count()>0?menu.id(0):0;return 0;}
    private void next(){if(menu.count()>0)selectedId=menu.id((selected()+1)%menu.count());}
    public RadarScreen(RadarMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=332;imageHeight=256;}
    @Override protected void init(){
        super.init();toggle=addRenderableWidget(LabUi.button(UiStyle.ECOLOGY,Component.translatable("pokelab.radar.disable"),b->{
            if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
        }).bounds(leftPos+180,topPos+230,142,20).build());
        next=addRenderableWidget(LabUi.button(UiStyle.ECOLOGY,Component.translatable("pokelab.radar.next"),b->next()).bounds(leftPos+180,topPos+207,142,20).build());
        zoom=addRenderableWidget(LabUi.button(UiStyle.ECOLOGY,Component.translatable("pokelab.radar.zoom.local"),b->local=!local).bounds(leftPos+12,topPos+231,150,18).build());
        LabUi.hint(toggle,"pokelab.ui.hint.radar");LabUi.hint(next,"pokelab.ui.hint.next");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(toggle!=null)toggle.setMessage(Component.translatable(menu.enabled()?"pokelab.radar.disable":"pokelab.radar.enable"));
        if(next!=null)next.active=menu.count()>1;
        if(zoom!=null){zoom.active=menu.count()>0;zoom.setMessage(Component.translatable(local?"pokelab.radar.zoom.local":"pokelab.radar.zoom.full"));}
        selected();super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    private int mapScale(){return local&&menu.count()>0?RadarGuidance.zoom(menu.scale(),menu.band(selected())):menu.scale();}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos,cx=x+CX,cy=y+CY;
        LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.ECOLOGY.accent);
        LabUi.panel(g,x+8,y+30,158,150,UiStyle.ECOLOGY.accent);
        g.fill(x+12,y+32,x+163,y+179,0xff081e1a);
        // Low-contrast static grid: avoid dense stripes and moving high-contrast trails.
        for(int gx=27;gx<163;gx+=24)g.fill(x+gx,y+34,x+gx+1,y+178,0xff142b25);
        for(int gy=46;gy<178;gy+=24)g.fill(x+12,y+gy,x+163,y+gy+1,0xff142b25);
        LabUi.panel(g,x+8,y+185,158,39,0xff526f7c);
        LabUi.panel(g,x+171,y+30,153,141,UiStyle.ECOLOGY.accent);
        LabUi.panel(g,x+171,y+174,153,78,UiStyle.ENERGY);
        g.fill(x+180,y+63,x+322,y+64,0xff344b56);
        g.fill(x+180,y+143,x+290,y+144,0xff344b56);
        g.enableScissor(x+12,y+32,x+163,y+179);
        for(int r:new int[]{16,32,49,65})ring(g,cx,cy,r,0xff315243);
        line(g,cx-R,cy,cx+R,cy,0xff315243);line(g,cx,cy-R,cx,cy+R,0xff315243);
        if(menu.status()!=0){
            drawSweep(g,cx,cy);
            // Signals stay stationary and are rendered over the soft sweep.
            if(menu.status()==2)for(int i=0;i<menu.count();i++){
                double px=menu.dx(i)*R/(double)mapScale(),pz=menu.dz(i)*R/(double)mapScale();
                double length=Math.hypot(px,pz);
                if(length>R){px*=R/length;pz*=R/length;}
                int bx=cx+(int)Math.round(px),bz=cy+(int)Math.round(pz);
                if(i==selected()&&menu.direction(i)<8&&Math.hypot(px,pz)<8){double a=menu.direction(i)*Math.PI/4;bx=cx+(int)Math.round(9*Math.sin(a));bz=cy-(int)Math.round(9*Math.cos(a));}
                int color=signalColor(menu.kind(i));
                ring(g,bx,bz,i==selected()?5:3,color);
                if(i==selected())ring(g,bx,bz,7,0xff799b8d);
                g.fill(bx-1,bz-1,bx+2,bz+2,0xffd4c38f);
            }
        }
        g.fill(cx-1,cy-1,cx+2,cy+2,0xff8dbca7);
        g.disableScissor();
        LabUi.bar(g,x+180,y+198,142,7,menu.energy(),menu.tier().capacity,UiStyle.ENERGY);
    }
    /** One bilinearly filtered textured quad, no overlapping pixel rays. */
    private static void drawSweep(GuiGraphics g,int cx,int cy){
        float angle=(float)((net.minecraft.Util.getMillis()%SWEEP_PERIOD)*360.0/SWEEP_PERIOD);
        g.flush();
        g.pose().pushPose();
        try{
            g.pose().translate(cx,cy,0);
            g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(angle));
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
            g.blit(SWEEP,-R,-R,2*R,2*R,0f,0f,128,128,128,128);
            g.flush();
        }finally{
            g.pose().popPose();
            com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        }
    }
    private static int signalColor(SwarmRules.Kind kind){return switch(kind){
        case COMMON->0xff6edcc2;case STORM->0xffefc75c;case LUNAR->0xffbc9bff;case POLAR->0xff9ddcff;case EXCEPTIONAL->0xffff8978;
    };}
    private static void ring(GuiGraphics g,int cx,int cy,int r,int color){
        int lastX=cx+r,lastY=cy;
        for(int i=1;i<=80;i++){double a=i*Math.PI*2/80;int x=cx+(int)Math.round(r*Math.cos(a)),y=cy+(int)Math.round(r*Math.sin(a));line(g,lastX,lastY,x,y,color);lastX=x;lastY=y;}
    }
    private static void line(GuiGraphics g,int x,int y,int x2,int y2,int color){
        int dx=Math.abs(x2-x),sx=x<x2?1:-1,dy=-Math.abs(y2-y),sy=y<y2?1:-1,err=dx+dy;
        while(true){g.fill(x,y,x+1,y+1,color);if(x==x2&&y==y2)break;int e=err*2;if(e>=dy){err+=dy;x+=sx;}if(e<=dx){err+=dx;y+=sy;}}
    }
    private void label(GuiGraphics g,Component text,int x,int y,int color){LabUi.text(g,font,text,x,y,x>=180?142:145,color);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,12,10,145,UiStyle.TEXT);
        LabUi.text(g,font,Component.literal("RF / "+menu.tier().name()),240,10,57,UiStyle.ECOLOGY.accent);
        LabUi.centered(g,font,Component.literal("N"),CX,34,10,0xff84bb9e);
        LabUi.centered(g,font,Component.literal("S"),CX,171,10,0xff84bb9e);
        label(g,Component.literal("W"),14,CY-4,0xff84bb9e);label(g,Component.literal("E"),154,CY-4,0xff84bb9e);
        label(g,Component.translatable("pokelab.radar.range",menu.tier().range),180,37,0xffa9d8c6);
        label(g,Component.literal(menu.tier().cost/20+" FE/t"),180,149,0xffa9d8c6);
        if(menu.tier()!=RadarTier.MK1){label(g,Component.translatable("pokelab.radio.nodes",menu.networkNodes(),menu.networkAntennas()),15,190,0xffa9d8c6);}
        if(menu.count()>0)label(g,Component.translatable("pokelab.radio.scale",mapScale()),15,214,0xff8db8ec);
        if(menu.count()>0)label(g,Component.literal("#"+menu.id(selected())+"  "+(selected()+1)+"/"+menu.count()+(menu.remote(selected())?" RF":"")),15,202,0xffe5cb82);
        label(g,Component.translatable(!menu.enabled()?"pokelab.radar.disabled":menu.status()==0?"pokelab.radar.off":menu.status()==2?"pokelab.radar.signals":"pokelab.radar.clear",menu.count()),180,50,menu.status()==2?0xffffd66b:0xffa9d8c6);
        if(menu.status()==2&&menu.count()>0){
            int i=selected();
            label(g,Component.translatable("cobblemon.species."+menu.species(i)+".name"),180,68,0xffe7f2ef);
            label(g,Component.translatable("pokelab.radar.distance",menu.band(i),menu.remote(i)?Math.min(menu.scale(),menu.band(i)+128):Math.min(menu.tier().range,menu.band(i)+128)),180,81,0xffa9d8c6);
            label(g,Component.translatable("pokelab.radar.direction",Component.translatable("pokelab.radar.compass."+menu.direction(i))),180,94,0xffd4c38f);
            label(g,menu.present(i)<0?Component.translatable("pokelab.radar.population_unknown"):Component.translatable("pokelab.radar.population",menu.present(i)),180,106,0xffa9d8c6);
            label(g,Component.translatable("pokelab.radar.time",menu.seconds(i)),180,118,0xffa9d8c6);
            label(g,Component.translatable("pokelab.swarm.kind."+menu.kind(i).code),180,131,signalColor(menu.kind(i)));
        }
        if(menu.status()!=0)label(g,Component.translatable("pokelab.radar.weather."+menu.weather()),180,160,0xffa9d8c6);
        if(menu.status()!=2||menu.count()==0)LabUi.centered(g,font,Component.translatable(menu.status()==0?"pokelab.ui.radar_wait":"pokelab.ui.radar_search"),235,89,108,UiStyle.MUTED);
        if(menu.tier()==RadarTier.MK1)label(g,Component.translatable("pokelab.ui.radar_local"),15,190,UiStyle.MUTED);
        LabUi.readout(g,font,LabUi.energy(menu.energy(),menu.tier().capacity),180,184,142,0xffdcb44f);
    }
}
