package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.machine.ProcessingCycle;
import io.github.selii0z.pokelab.machine.SynthesizerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class SynthesizerScreen extends AbstractContainerScreen<SynthesizerMenu> {
    public SynthesizerScreen(SynthesizerMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);imageWidth=176;imageHeight=178;inventoryLabelY=85;
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick){
        super.render(graphics,mouseX,mouseY,partialTick);renderTooltip(graphics,mouseX,mouseY);
    }
    @Override protected void renderBg(GuiGraphics g,float partialTick,int mouseX,int mouseY){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+176,y+178,0xff293a43);
        g.fill(x+2,y+2,x+174,y+176,0xffe6eef0);
        g.fill(x+5,y+20,x+171,y+82,0xffbacbd1);
        for(int i=0;i<3;i++)slot(g,x+26+i*24,y+27);
        for(int i=0;i<5;i++)slot(g,x+44+i*18,y+63);
        slot(g,x+134,y+27);
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)slot(g,x+8+col*18,y+96+row*18);
        for(int col=0;col<9;col++)slot(g,x+8+col*18,y+154);
        int charge=46*menu.energy()/20000;
        g.fill(x+8,y+46,x+54,y+51,0xff415761);
        if(charge>0)g.fill(x+8,y+46,x+8+charge,y+51,0xffe6b24a);
        int width=30*menu.progress()/ProcessingCycle.DURATION;
        g.fill(x+96,y+30,x+126,y+39,0xff415761);
        if(width>0)g.fill(x+96,y+30,x+96+width,y+39,0xff32b9a2);
    }
    private static void slot(GuiGraphics g,int x,int y){
        g.fill(x-1,y-1,x+17,y+17,0xff647781);
        g.fill(x,y,x+16,y+16,0xff98aeb7);
        g.fill(x,y+15,x+16,y+16,0xffdce7ea);
    }
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){
        super.renderLabels(g,mouseX,mouseY);
        int percent=100*menu.progress()/ProcessingCycle.DURATION;
        g.drawString(font,Component.literal(menu.energy()+" FE"),8,53,0xff263c46,false);
        g.drawCenteredString(font,Component.literal(percent+"%"),111,43,0xff263c46);
        g.drawString(font,Component.translatable("pokelab.synth.buffer"),83,53,0xff263c46,false);
    }
}
