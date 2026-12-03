package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.incubation.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class IncubatorScreen extends AbstractContainerScreen<IncubatorMenu> {
    public IncubatorScreen(IncubatorMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=208;imageHeight=206;inventoryLabelY=113;}
    @Override public void render(GuiGraphics g,int mx,int my,float dt){super.render(g,mx,my,dt);renderTooltip(g,mx,my);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.SECURITY.accent);
        LabUi.panel(g,x+5,y+20,121,89,UiStyle.SECURITY.accent);
        LabUi.panel(g,x+130,y+20,73,65,UiStyle.ENERGY);
        LabUi.panel(g,x+5,y+111,198,90,0xff526f7c);
        g.fill(x+130,y+86,x+203,y+108,0xff172832);
        for(int i=0;i<menu.tier().eggs;i++)slot(g,x+menu.eggX(i),y+menu.eggY(i));
        slot(g,x+158,y+32);
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)slot(g,x+24+col*18,y+124+row*18);
        for(int col=0;col<9;col++)slot(g,x+8+col*18,y+182);
        LabUi.bar(g,x+12,y+101,184,5,menu.energy(),menu.tier().capacity,UiStyle.ENERGY);
    }
    private static void slot(GuiGraphics g,int x,int y){LabUi.socket(g,x,y,0xff385765);}
    private static String time(int ticks){
        long seconds=(ticks+19L)/20L;
        if(seconds<60)return seconds+"s";
        if(seconds<3600)return ((seconds+59)/60)+"m";
        return ((seconds+3599)/3600)+"h";
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.text(g,font,title,8,7,192,UiStyle.TEXT);
        LabUi.text(g,font,playerInventoryTitle,24,113,160,UiStyle.TEXT);
        LabUi.centered(g,font,Component.translatable("pokelab.incubator.catalyst"),166,22,68,UiStyle.ENERGY);
        for(int i=0;i<menu.tier().eggs;i++){
            int ticks=menu.remaining(i);
            Component status=ticks<0?Component.literal("--"):ticks==0?Component.translatable("pokelab.incubator.done"):Component.literal(time(ticks));
            LabUi.centered(g,font,status,menu.eggX(i)+8,menu.eggY(i)+17,34,ticks==0?0xff79d8bc:UiStyle.TEXT);
        }
        LabUi.centered(g,font,Component.literal("x"+(menu.boost()>0?menu.tier().boostSpeed:menu.tier().speed)),166,52,66,UiStyle.TEXT);
        LabUi.centered(g,font,Component.literal((menu.boost()+19)/20+"s"),166,64,66,UiStyle.MUTED);
        LabUi.text(g,font,Component.literal(menu.energy()+" / "+menu.tier().capacity+" FE"),12,91,184,UiStyle.ENERGY);
    }
}
