package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.incubation.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class IncubatorScreen extends AbstractContainerScreen<IncubatorMenu> {
    public IncubatorScreen(IncubatorMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=176;imageHeight=182;inventoryLabelY=89;}
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){super.render(g,mouseX,mouseY,partialTick);renderTooltip(g,mouseX,mouseY);}
    @Override protected void renderBg(GuiGraphics g,float partialTick,int mouseX,int mouseY){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+176,y+182,0xff293a43);g.fill(x+2,y+2,x+174,y+180,0xffe6eef0);
        g.fill(x+6,y+19,x+170,y+85,0xffb5c9d0);
        slot(g,x+35,y+31);slot(g,x+125,y+31);
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)slot(g,x+8+col*18,y+100+row*18);
        for(int col=0;col<9;col++)slot(g,x+8+col*18,y+158);
        g.fill(x+12,y+75,x+164,y+81,0xff425861);
        int charge=152*menu.energy()/IncubatorEntity.CAPACITY;
        if(charge>0)g.fill(x+12,y+75,x+12+charge,y+81,0xffe5b34a);
    }
    private static void slot(GuiGraphics g,int x,int y){g.fill(x-1,y-1,x+17,y+17,0xff657984);g.fill(x,y,x+16,y+16,0xff92aab3);g.fill(x,y+15,x+16,y+16,0xffe1e9ed);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        super.renderLabels(g,mx,my);
        g.drawCenteredString(font,Component.translatable("pokelab.incubator.egg"),43,21,0xff263c46);
        g.drawCenteredString(font,Component.translatable("pokelab.incubator.catalyst"),133,21,0xff263c46);
        int ticks=menu.remaining();
        Component status=ticks<0?Component.translatable("pokelab.incubator.wait"):ticks==0?Component.translatable("pokelab.incubator.ready"):Component.translatable("pokelab.incubator.remaining",(ticks+19L)/20L);
        g.drawCenteredString(font,status,88,52,0xff263c46);
        g.drawString(font,Component.literal(menu.energy()+" FE"),12,64,0xff263c46,false);
        g.drawString(font,Component.literal(menu.boost()>0?"x4":"x2"),139,64,0xff263c46,false);
    }
}
