package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.incubation.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Passive storage with read-only individual egg tracking. Vanilla pickup and shift-click are unchanged. */
public final class CryoScreen extends AbstractContainerScreen<CryoMenu>{
    private int selected=-1;
    private Button previous,next;
    public CryoScreen(CryoMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=300;imageHeight=176;inventoryLabelY=83;}
    @Override protected void init(){
        super.init();
        previous=addRenderableWidget(LabUi.button(UiStyle.SECURITY,Component.literal("<"),b->selected=menu.nextOccupied(selected<0?0:selected,-1)).bounds(leftPos+183,topPos+144,50,20).build());
        next=addRenderableWidget(LabUi.button(UiStyle.SECURITY,Component.literal(">"),b->selected=menu.nextOccupied(selected,1)).bounds(leftPos+239,topPos+144,50,20).build());
        LabUi.hint(previous,"pokelab.analyzer.previous_egg");LabUi.hint(next,"pokelab.analyzer.next_egg");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(!EmbryoReport.validSlot(selected)||!menu.getSlot(selected).hasItem())selected=menu.nextOccupied(-1,1);
        // Hover to inspect, or use the arrows. Clicking the inventory still picks up the egg.
        for(int i=0;i<EmbryoReport.STORAGE_SLOTS;i++){
            int sx=leftPos+8+(i%9)*18,sy=topPos+26+(i/9)*18;
            if(mx>=sx&&mx<sx+16&&my>=sy&&my<sy+16&&menu.getSlot(i).hasItem())selected=i;
        }
        if(previous!=null)previous.active=next.active=selected>=0;
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.SECURITY.accent);
        LabUi.panel(g,x+5,y+20,166,59,UiStyle.SECURITY.accent);
        LabUi.panel(g,x+5,y+81,166,90,0xff526f7c);
        LabUi.panel(g,x+176,y+20,119,151,UiStyle.SECURITY.accent);
        for(var slot:menu.slots)LabUi.socket(g,x+slot.x,y+slot.y,0xff385765);
        for(int i=0;i<EmbryoReport.STORAGE_SLOTS;i++){
            int sx=x+8+(i%9)*18,sy=y+26+(i/9)*18;
            if(menu.remaining(i)==0)g.fill(sx,sy+14,sx+16,sy+16,0xff289c6c);
            if(i==selected){g.fill(sx-1,sy-1,sx+17,sy,UiStyle.ENERGY);g.fill(sx-1,sy+16,sx+17,sy+17,UiStyle.ENERGY);}
        }
        g.fill(x+181,y+37,x+290,y+38,0xff344957);
        g.fill(x+181,y+87,x+290,y+88,0xff344957);
        if(selected>=0){
            LabUi.socket(g,x+227,y+45,UiStyle.SECURITY.accent);
            g.renderItem(menu.getSlot(selected).getItem(),x+227,y+45);
        }
    }
    private void label(GuiGraphics g,String key,int x,int y,int max,int color,Object... args){LabUi.text(g,font,Component.translatable("pokelab.cryo."+key,args),x,y,max,color);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,8,7,284,UiStyle.TEXT);
        LabUi.text(g,font,playerInventoryTitle,8,83,160,UiStyle.TEXT);
        LabUi.centered(g,font,Component.translatable("pokelab.cryo.count",menu.occupied(),menu.ready()),88,65,154,UiStyle.TEXT);
        if(selected<0){label(g,"details",181,26,109,UiStyle.TEXT);label(g,"empty",181,51,109,UiStyle.MUTED);return;}
        int ticks=menu.remaining(selected);
        label(g,"selected",181,26,109,UiStyle.TEXT,selected+1);
        LabUi.centered(g,font,Component.translatable("pokelab.cryo."+(ticks==0?"ready":ticks<0?"unknown":"frozen")),235,67,109,ticks==0?0xff79d8bc:UiStyle.SECURITY.accent);
        label(g,"remaining",181,94,109,UiStyle.MUTED);
        LabUi.centered(g,font,Component.literal(IncubationMath.clock(ticks)),235,108,109,UiStyle.TEXT);
        label(g,"paused",181,125,109,UiStyle.MUTED);
    }
}
