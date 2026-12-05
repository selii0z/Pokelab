package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.incubation.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Each time button selects an egg without picking it up; ordinary inventory input stays vanilla. */
public final class IncubatorScreen extends AbstractContainerScreen<IncubatorMenu> {
    private final Button[] eggs;
    private int selected=-1;
    public IncubatorScreen(IncubatorMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);imageWidth=320;imageHeight=226;inventoryLabelY=137;eggs=new Button[menu.tier().eggs];
    }
    @Override protected void init(){
        super.init();
        for(int i=0;i<eggs.length;i++){
            final int index=i;
            eggs[i]=addRenderableWidget(LabUi.button(UiStyle.SECURITY,Component.empty(),b->selected=index)
                .bounds(leftPos+menu.eggX(i)-20,topPos+menu.eggY(i)+19,56,16).build());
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
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.SECURITY.accent,19);
        LabUi.panel(g,x+5,y+20,191,111,UiStyle.SECURITY.accent);
        LabUi.panel(g,x+5,y+134,191,88,0xff526f7c);
        LabUi.panel(g,x+200,y+20,115,111,UiStyle.SECURITY.accent);
        LabUi.panel(g,x+200,y+134,115,88,UiStyle.ENERGY);
        for(var slot:menu.slots)LabUi.socket(g,x+slot.x,y+slot.y,0xff385765);
        for(int i=0;i<eggs.length;i++){
            int sx=x+menu.eggX(i),sy=y+menu.eggY(i);
            int color=menu.remaining(i)==0?0xff79d8bc:menu.running(i)?0xff8fa9dc:0xff54646c;
            if(menu.getSlot(i).hasItem())g.fill(sx+1,sy+15,sx+15,sy+16,color);
            if(i==selected){
                g.fill(sx-2,sy-2,sx+18,sy-1,UiStyle.ENERGY);
                g.fill(sx-2,sy+17,sx+18,sy+18,UiStyle.ENERGY);
                g.fill(sx-2,sy-1,sx-1,sy+17,UiStyle.ENERGY);
                g.fill(sx+17,sy-1,sx+18,sy+17,UiStyle.ENERGY);
            }
        }
        LabUi.bar(g,x+12,y+123,177,5,menu.energy(),menu.tier().capacity,UiStyle.ENERGY);
        g.fill(x+205,y+36,x+310,y+37,0xff344957);
        g.fill(x+205,y+85,x+310,y+86,0xff344957);
        if(selected>=0){
            LabUi.socket(g,x+207,y+42,UiStyle.SECURITY.accent);
            g.renderItem(menu.getSlot(selected).getItem(),x+207,y+42);
        }
    }
    private void label(GuiGraphics g,String key,int x,int y,int max,int color,Object... args){
        LabUi.text(g,font,Component.translatable("pokelab.incubator."+key,args),x,y,max,color);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,8,7,304,UiStyle.TEXT);
        LabUi.text(g,font,playerInventoryTitle,17,137,170,UiStyle.TEXT);
        LabUi.readout(g,font,LabUi.energy(menu.energy(),menu.tier().capacity),12,112,177,UiStyle.ENERGY);
        LabUi.centered(g,font,Component.translatable("pokelab.incubator.catalyst"),257,139,105,UiStyle.ENERGY);
        label(g,"speed",205,174,105,UiStyle.TEXT,menu.boost()>0?menu.tier().boostSpeed:menu.tier().speed);
        label(g,"boost_left",205,187,105,UiStyle.MUTED,IncubationMath.clock(menu.boost()));
        label(g,"queued",205,200,105,UiStyle.MUTED,menu.catalystCount());
        if(selected<0){
            label(g,"details",205,26,105,UiStyle.TEXT);
            label(g,"select_empty",205,47,105,UiStyle.MUTED);
            label(g,"select_hint_short",205,61,105,UiStyle.MUTED);
            return;
        }
        int ticks=menu.remaining(selected);
        label(g,"selected",205,26,105,UiStyle.TEXT,selected+1);
        String status=ticks<0?"unknown":ticks==0?"done":menu.running(selected)?"running":"waiting";
        label(g,status,229,46,81,ticks==0?0xff79d8bc:menu.running(selected)?0xff9ecddb:UiStyle.ENERGY);
        label(g,"eta",205,63,105,UiStyle.MUTED);
        LabUi.readout(g,font,Component.literal(IncubationMath.clock(menu.estimatedTicks(selected))),205,74,105,UiStyle.TEXT);
        label(g,"natural_time",205,90,105,UiStyle.MUTED);
        LabUi.readout(g,font,Component.literal(IncubationMath.clock(ticks)),205,101,105,UiStyle.SECURITY.accent);
        label(g,ticks==0?"take_ready":"eta_hint",205,115,105,UiStyle.MUTED);
    }
}
