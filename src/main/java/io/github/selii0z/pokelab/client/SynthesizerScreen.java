package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.machine.ProcessingCycle;
import io.github.selii0z.pokelab.machine.SynthesizerMenu;
import io.github.selii0z.pokelab.machine.SynthesizerLayout;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class SynthesizerScreen extends AbstractContainerScreen<SynthesizerMenu> {
    private static final int ACCENT=UiStyle.ENGINEERING.accent;
    private Button mode,redstone;
    private final Button[] faces=new Button[6];
    private static final String[] DIRECTIONS={"down","up","north","south","west","east"};
    public SynthesizerScreen(SynthesizerMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);imageWidth=SynthesizerLayout.WIDTH;imageHeight=SynthesizerLayout.HEIGHT;
    }
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void init(){
        super.init();
        mode=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(1)).bounds(leftPos+207,topPos+46,113,18).build());
        for(int i=0;i<6;i++){final int face=i;faces[i]=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(10+face)).bounds(leftPos+207,topPos+79+i*19,113,17).build());}
        redstone=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(16)).bounds(leftPos+207,topPos+209,113,18).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(mode!=null){mode.active=redstone.active=menu.canConfigure();mode.setMessage(Component.translatable(menu.automatic()?"pokelab.automation.auto":"pokelab.automation.manual"));
            for(int i=0;i<6;i++){faces[i].active=menu.canConfigure();faces[i].setMessage(Component.translatable("pokelab.automation.face",Component.translatable("pokelab.automation.direction."+DIRECTIONS[i]),Component.translatable("pokelab.automation.role."+menu.faceRole(i))));}
            redstone.setMessage(Component.translatable("pokelab.automation.redstone."+menu.redstoneMode()));}
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,ACCENT);
        LabUi.panel(g,x+8,y+31,187,78,ACCENT);
        LabUi.panel(g,x+8,y+113,187,38,UiStyle.RESEARCH.accent);
        LabUi.panel(g,x+8,y+155,187,91,0xff526f7c);
        LabUi.panel(g,x+201,y+31,127,212,ACCENT);
        for(int i=0;i<9;i++)LabUi.socket(g,x+SynthesizerLayout.machineX(i),y+SynthesizerLayout.machineY(i),i==8?ACCENT:0xff385765);
        for(int i=0;i<36;i++)LabUi.socket(g,x+SynthesizerLayout.playerX(i),y+SynthesizerLayout.playerY(i),0xff385765);
        g.fill(x+110,y+58,x+138,y+64,0xff0a161f);
        LabUi.bar(g,x+110,y+58,28,6,menu.progress(),ProcessingCycle.DURATION,ACCENT);
        // Arrow points toward the result, independent of production progress.
        g.fill(x+139,y+59,x+143,y+63,ACCENT);g.fill(x+143,y+60,x+145,y+62,ACCENT);
        LabUi.bar(g,x+15,y+99,172,5,menu.energy(),20000,UiStyle.ENERGY);
        g.fill(x+207,y+197,x+320,y+198,0xff344b56);
    }
    private void label(GuiGraphics g,String key,int x,int y,int max,int color){LabUi.text(g,font,Component.translatable(key),x,y,max,color);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.text(g,font,title,12,10,224,UiStyle.TEXT);
        LabUi.text(g,font,Component.literal("01 / FE"),280,10,44,ACCENT);
        label(g,"pokelab.ui.inputs",15,37,110,UiStyle.MUTED);
        label(g,"pokelab.ui.output",151,37,37,ACCENT);
        LabUi.centered(g,font,Component.literal(100*menu.progress()/ProcessingCycle.DURATION+"%"),124,70,42,UiStyle.TEXT);
        label(g,"pokelab.ui.synth_recipe",15,79,172,UiStyle.MUTED);
        LabUi.text(g,font,Component.literal(menu.energy()+" / 20000 FE"),15,89,172,ACCENT);
        label(g,"pokelab.synth.buffer",15,118,172,UiStyle.TEXT);
        LabUi.text(g,font,playerInventoryTitle,15,160,172,UiStyle.TEXT);
        label(g,"pokelab.ui.automation",207,35,113,ACCENT);
        label(g,"pokelab.automation.faces",207,68,113,UiStyle.MUTED);
        label(g,"pokelab.automation.signal",207,200,113,UiStyle.MUTED);
        LabUi.centered(g,font,Component.translatable(menu.signalPermits()?"pokelab.automation.permitted":"pokelab.automation.blocked"),264,232,113,menu.signalPermits()?0xff79d8bc:0xffe6c46a);
    }
}
