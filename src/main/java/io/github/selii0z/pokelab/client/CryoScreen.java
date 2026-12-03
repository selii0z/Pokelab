package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.incubation.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class CryoScreen extends AbstractContainerScreen<CryoMenu>{
    public CryoScreen(CryoMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=176;imageHeight=176;inventoryLabelY=83;}
    @Override public void render(GuiGraphics g,int mx,int my,float dt){super.render(g,mx,my,dt);renderTooltip(g,mx,my);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+176,y+176,0xff293a43);g.fill(x+2,y+2,x+174,y+174,0xffe6eef0);
        g.fill(x+5,y+20,x+171,y+79,0xffb5c9d0);
        for(int i=0;i<EmbryoReport.STORAGE_SLOTS;i++){
            int sx=x+8+(i%9)*18,sy=y+26+(i/9)*18;
            slot(g,sx,sy);
            if(EggTimer.remaining(menu.getSlot(i).getItem())==0)g.fill(sx,sy+14,sx+16,sy+16,0xff289c6c);
        }
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)slot(g,x+8+c*18,y+94+r*18);
        for(int c=0;c<9;c++)slot(g,x+8+c*18,y+152);
    }
    private static void slot(GuiGraphics g,int x,int y){g.fill(x-1,y-1,x+17,y+17,0xff657984);g.fill(x,y,x+16,y+16,0xff92aab3);g.fill(x,y+15,x+16,y+16,0xffe1e9ed);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        super.renderLabels(g,mx,my);
        g.drawCenteredString(font,Component.translatable("pokelab.cryo.count",menu.occupied(),menu.ready()),88,65,0xff263c46);
    }
}
