package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.incubation.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class IncubatorScreen extends AbstractContainerScreen<IncubatorMenu> {
    private static final int ACCENT=UiStyle.INCUBATION.accent;
    private final Button[] eggs;
    private int selected=-1;
    public IncubatorScreen(IncubatorMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);imageWidth=340;imageHeight=252;inventoryLabelY=160;eggs=new Button[menu.tier().eggs];
    }
    @Override protected void init(){
        super.init();
        for(int i=0;i<eggs.length;i++){
            final int index=i;
            eggs[i]=addRenderableWidget(LabUi.button(UiStyle.INCUBATION,Component.empty(),b->selected=index)
                .bounds(leftPos+menu.eggX(i)-19,topPos+menu.eggY(i)+19,54,15).build());
            LabUi.hint(eggs[i],"pokelab.incubator.select_hint");
        }
    }
    private void refreshSelection(){
        if(selected>=0&&selected<eggs.length&&menu.getSlot(selected).hasItem())return;
        selected=-1;
        for(int i=0;i<eggs.length;i++)if(menu.getSlot(i).hasItem()){selected=i;break;}
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        refreshSelection();
        for(int i=0;i<eggs.length;i++)if(eggs[i]!=null){
            int ticks=menu.remaining(i);eggs[i].active=menu.getSlot(i).hasItem();
            eggs[i].setMessage(ticks==0?Component.translatable("pokelab.incubator.done"):Component.literal(IncubationMath.clock(menu.estimatedTicks(i))));
        }
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    private Component tr(String key,Object... args){return Component.translatable("pokelab.incubator."+key,args);}
    private int stateColor(int i){return menu.remaining(i)==0?UiStyle.READY:menu.running(i)?ACCENT:menu.getSlot(i).hasItem()?UiStyle.ENERGY:UiStyle.MUTED;}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,ACCENT,23);
        LabUi.panel(g,x+5,y+24,194,129,ACCENT);
        LabUi.panel(g,x+5,y+156,194,91,0xff526f7c);
        LabUi.panel(g,x+203,y+24,132,129,ACCENT);
        LabUi.panel(g,x+203,y+156,132,91,UiStyle.ENERGY);
        for(int i=0;i<eggs.length;i++){
            int sx=x+menu.eggX(i),sy=y+menu.eggY(i),color=stateColor(i);
            LabUi.surface(g,sx-21,sy-5,58,41,i==selected?UiStyle.ENERGY:0xff405d6b,0xff213845,0xff0d1e2b);
            g.fill(sx-17,sy-3,sx-11,sy-2,color);
            g.fill(sx+25,sy-3,sx+31,sy-2,color);
            if(menu.running(i)){
                int phase=(int)((net.minecraft.Util.getMillis()/100)%12);
                g.fill(sx-12,sy+phase,sx-10,sy+phase+3,ACCENT);
                g.fill(sx+26,sy+phase,sx+28,sy+phase+3,ACCENT);
            }
        }
        for(var slot:menu.slots)LabUi.socket(g,x+slot.x,y+slot.y,0xff385765);
        LabUi.bar(g,x+12,y+146,180,4,menu.energy(),menu.tier().capacity,UiStyle.ENERGY);
        if(selected>=0)LabUi.itemPreview(g,menu.getSlot(selected).getItem(),x+211,y+44,32,ACCENT);
        LabUi.bar(g,x+211,y+236,116,5,menu.boost(),IncubationMath.BOOST_DURATION,UiStyle.ENERGY);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,8,7,210,UiStyle.TEXT);
        LabUi.fitted(g,font,Component.translatable("pokelab.ui.module_incubation"),276,8,112,ACCENT,.9f);
        LabUi.section(g,font,9,26,186,tr("chambers",eggs.length),10,ACCENT);
        LabUi.text(g,font,playerInventoryTitle,17,160,174,UiStyle.TEXT);
        LabUi.readout(g,font,LabUi.energy(menu.energy(),menu.tier().capacity),12,136,180,UiStyle.ENERGY);
        LabUi.section(g,font,207,27,124,selected<0?tr("details"):tr("selected",selected+1),10,ACCENT);
        LabUi.section(g,font,207,159,124,tr("catalyst"),7,UiStyle.ENERGY);
        LabUi.text(g,font,tr("speed",menu.boost()>0?menu.tier().boostSpeed:menu.tier().speed),244,181,83,UiStyle.TEXT);
        LabUi.text(g,font,tr("queued",menu.catalystCount()),211,204,116,UiStyle.MUTED);
        LabUi.text(g,font,tr("boost_left",IncubationMath.clock(menu.boost())),211,220,116,UiStyle.ENERGY);
        if(selected<0){
            LabUi.centered(g,font,tr("select_empty"),269,82,116,UiStyle.MUTED);
            LabUi.centered(g,font,tr("select_hint_short"),269,98,116,UiStyle.TEXT);
            return;
        }
        int ticks=menu.remaining(selected);
        String status=ticks<0?"unknown":ticks==0?"done":menu.running(selected)?"running":"waiting";
        LabUi.indicator(g,font,247,53,80,tr(status),stateColor(selected));
        LabUi.metric(g,font,211,79,116,31,tr("eta"),Component.literal(IncubationMath.clock(menu.estimatedTicks(selected))),UiStyle.TEXT);
        LabUi.metric(g,font,211,114,116,31,tr("natural_time"),Component.literal(IncubationMath.clock(ticks)),ACCENT);
    }
}
