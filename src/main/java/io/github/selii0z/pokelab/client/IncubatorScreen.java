package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.incubation.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class IncubatorScreen extends AbstractContainerScreen<IncubatorMenu> {
    public IncubatorScreen(IncubatorMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=176;imageHeight=206;inventoryLabelY=113;}
    @Override public void render(GuiGraphics g,int mx,int my,float dt){super.render(g,mx,my,dt);renderTooltip(g,mx,my);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+176,y+206,0xff293a43);g.fill(x+2,y+2,x+174,y+204,0xffe6eef0);
        g.fill(x+6,y+19,x+170,y+109,0xffb5c9d0);
        for(int i=0;i<menu.tier().eggs;i++)slot(g,x+menu.eggX(i),y+menu.eggY(i));
        slot(g,x+137,y+32);
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)slot(g,x+8+col*18,y+124+row*18);
        for(int col=0;col<9;col++)slot(g,x+8+col*18,y+182);
        g.fill(x+12,y+101,x+164,y+105,0xff425861);
        int charge=152*menu.energy()/menu.tier().capacity;
        if(charge>0)g.fill(x+12,y+101,x+12+charge,y+105,0xffe5b34a);
    }
    private static void slot(GuiGraphics g,int x,int y){g.fill(x-1,y-1,x+17,y+17,0xff657984);g.fill(x,y,x+16,y+16,0xff92aab3);g.fill(x,y+15,x+16,y+16,0xffe1e9ed);}
    private static String time(int ticks){
        long seconds=(ticks+19L)/20L;
        if(seconds<60)return seconds+"s";
        if(seconds<3600)return ((seconds+59)/60)+"m";
        return ((seconds+3599)/3600)+"h";
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        super.renderLabels(g,mx,my);
        g.drawCenteredString(font,Component.translatable("pokelab.incubator.catalyst"),145,21,0xff263c46);
        for(int i=0;i<menu.tier().eggs;i++){
            int ticks=menu.remaining(i);
            Component status=ticks<0?Component.literal("--"):ticks==0?Component.translatable("pokelab.incubator.done"):Component.literal(time(ticks));
            g.drawCenteredString(font,status,menu.eggX(i)+8,menu.eggY(i)+17,ticks==0?0xff14633d:0xff263c46);
        }
        g.drawCenteredString(font,Component.literal("x"+(menu.boost()>0?menu.tier().boostSpeed:menu.tier().speed)),145,52,0xff263c46);
        g.drawCenteredString(font,Component.literal((menu.boost()+19)/20+"s"),145,64,0xff263c46);
        g.drawString(font,Component.literal(menu.energy()+" / "+menu.tier().capacity+" FE"),12,91,0xff263c46,false);
    }
}
