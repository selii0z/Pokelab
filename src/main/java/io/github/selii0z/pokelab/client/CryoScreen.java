package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.incubation.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Passive storage. Inspection never changes egg data or vanilla inventory operations. */
public final class CryoScreen extends AbstractContainerScreen<CryoMenu>{
    private static final int ACCENT=UiStyle.CRYOGENIC.accent;
    private int selected=-1;
    private Button previous,next;
    public CryoScreen(CryoMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=320;imageHeight=210;inventoryLabelY=115;}
    @Override protected void init(){
        super.init();
        previous=addRenderableWidget(LabUi.button(UiStyle.CRYOGENIC,Component.literal("<"),b->selected=menu.nextOccupied(selected<0?0:selected,-1)).bounds(leftPos+194,topPos+181,54,20).build());
        next=addRenderableWidget(LabUi.button(UiStyle.CRYOGENIC,Component.literal(">"),b->selected=menu.nextOccupied(selected,1)).bounds(leftPos+254,topPos+181,54,20).build());
        LabUi.hint(previous,"pokelab.analyzer.previous_egg");LabUi.hint(next,"pokelab.analyzer.next_egg");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(!EmbryoReport.validSlot(selected)||!menu.getSlot(selected).hasItem())selected=menu.nextOccupied(-1,1);
        for(int i=0;i<EmbryoReport.STORAGE_SLOTS;i++){
            var slot=menu.getSlot(i);int sx=leftPos+slot.x,sy=topPos+slot.y;
            if(mx>=sx&&mx<sx+16&&my>=sy&&my<sy+16&&slot.hasItem())selected=i;
        }
        if(previous!=null)previous.active=next.active=selected>=0;
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    private Component tr(String key,Object... args){return Component.translatable("pokelab.cryo."+key,args);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,ACCENT,23);
        LabUi.panel(g,x+5,y+24,174,85,ACCENT);
        LabUi.panel(g,x+5,y+112,174,93,0xff526f7c);
        LabUi.panel(g,x+183,y+24,132,181,ACCENT);
        for(var slot:menu.slots)LabUi.socket(g,x+slot.x,y+slot.y,0xff385765);
        for(int i=0;i<EmbryoReport.STORAGE_SLOTS;i++){
            var slot=menu.getSlot(i);int sx=x+slot.x,sy=y+slot.y;
            if(slot.hasItem())g.fill(sx+2,sy+15,sx+14,sy+16,menu.remaining(i)==0?UiStyle.READY:ACCENT);
            if(i==selected){g.fill(sx-1,sy-1,sx+17,sy,UiStyle.ENERGY);g.fill(sx-1,sy+16,sx+17,sy+17,UiStyle.ENERGY);}
        }
        LabUi.bar(g,x+12,y+99,160,5,menu.occupied(),EmbryoReport.STORAGE_SLOTS,ACCENT);
        if(selected>=0)LabUi.itemPreview(g,menu.getSlot(selected).getItem(),x+226,y+46,46,ACCENT);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,8,7,202,UiStyle.TEXT);
        LabUi.fitted(g,font,Component.translatable("pokelab.ui.module_cryo"),263,8,102,ACCENT,.9f);
        LabUi.section(g,font,9,26,166,tr("storage_bay"),10,ACCENT);
        LabUi.text(g,font,playerInventoryTitle,12,115,160,UiStyle.TEXT);
        LabUi.centered(g,font,tr("count",menu.occupied(),menu.ready()),92,86,160,UiStyle.TEXT);
        LabUi.section(g,font,187,27,124,selected<0?tr("details"):tr("selected",selected+1),10,ACCENT);
        if(selected<0){LabUi.centered(g,font,tr("empty"),249,83,116,UiStyle.MUTED);return;}
        int ticks=menu.remaining(selected);
        LabUi.indicator(g,font,191,98,116,tr(ticks==0?"ready":ticks<0?"unknown":"frozen"),ticks==0?UiStyle.READY:ACCENT);
        LabUi.metric(g,font,191,116,116,37,tr("remaining"),Component.literal(IncubationMath.clock(ticks)),ACCENT);
        LabUi.fitted(g,font,tr("paused"),249,161,116,UiStyle.MUTED,.85f);
    }
}
