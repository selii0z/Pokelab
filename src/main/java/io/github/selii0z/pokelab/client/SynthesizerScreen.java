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
    private Button mode,redstone,recipeTab,configTab;
    private boolean configuration;
    private final ProductionGuide guide=new ProductionGuide(ProductionGuide.recipe("pokelab.ui.thermal_recipe",ProcessingCycle.DURATION,20,
        ProductionGuide.ingredient("pokelab:thermal_catalyst",1),ProductionGuide.ingredient("pokelab:sample_vial",1),
        ProductionGuide.ingredient("minecraft:blaze_powder",1),ProductionGuide.ingredient("minecraft:redstone",1)));
    private final Button[] faces=new Button[6];
    private static final String[] DIRECTIONS={"down","up","north","south","west","east"};
    public SynthesizerScreen(SynthesizerMenu menu,Inventory inventory,Component title){
        super(menu,inventory,title);imageWidth=SynthesizerLayout.WIDTH;imageHeight=SynthesizerLayout.HEIGHT;
    }
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void init(){
        super.init();
        recipeTab=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.ui.process_tab"),b->configuration=false).bounds(leftPos+205,topPos+35,60,18).tab().build());
        configTab=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.ui.config_tab"),b->configuration=true).bounds(leftPos+267,topPos+35,60,18).tab().build());
        mode=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(1)).bounds(leftPos+207,topPos+55,113,18).build());
        for(int i=0;i<6;i++){final int face=i;faces[i]=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(10+face)).bounds(leftPos+207,topPos+87+i*18,113,17).build());}
        redstone=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(16)).bounds(leftPos+207,topPos+209,113,18).build());
        LabUi.hint(mode,"pokelab.ui.hint.mode");for(Button face:faces)LabUi.hint(face,"pokelab.ui.hint.face");LabUi.hint(redstone,"pokelab.ui.hint.redstone");LabUi.hint(recipeTab,"pokelab.ui.hint.recipes");LabUi.hint(configTab,"pokelab.ui.hint.settings");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(mode!=null){recipeTab.active=configuration;configTab.active=!configuration;mode.visible=redstone.visible=configuration;mode.active=redstone.active=configuration&&menu.canConfigure();mode.setMessage(Component.translatable(menu.automatic()?"pokelab.automation.auto":"pokelab.automation.manual"));
            for(int i=0;i<6;i++){faces[i].visible=configuration;faces[i].active=configuration&&menu.canConfigure();faces[i].setMessage(Component.translatable("pokelab.automation.face",Component.translatable("pokelab.automation.direction."+DIRECTIONS[i]),Component.translatable("pokelab.automation.role."+menu.faceRole(i))));}
            redstone.setMessage(Component.translatable("pokelab.automation.redstone."+menu.redstoneMode()));}
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);if(!configuration)guide.tooltip(g,font,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,ACCENT);
        LabUi.panel(g,x+8,y+31,187,78,ACCENT);
        for(int i=0;i<3;i++)LabUi.surface(g,x+SynthesizerLayout.machineX(i)-3,y+SynthesizerLayout.machineY(i)-3,22,22,0xff496572,0xff263744,UiStyle.BODY);
        LabUi.surface(g,x+158,y+47,24,24,ACCENT,0xff293844,UiStyle.BODY);
        LabUi.panel(g,x+8,y+113,187,38,UiStyle.RESEARCH.accent);
        LabUi.panel(g,x+8,y+155,187,91,0xff526f7c);
        LabUi.panel(g,x+201,y+31,130,212,ACCENT);
        if(!configuration)guide.draw(g,font,x+201,y+61,ACCENT);
        for(int i=0;i<9;i++)LabUi.socket(g,x+SynthesizerLayout.machineX(i),y+SynthesizerLayout.machineY(i),i==8?ACCENT:0xff385765);
        for(int i=0;i<36;i++)LabUi.socket(g,x+SynthesizerLayout.playerX(i),y+SynthesizerLayout.playerY(i),0xff385765);
        g.fill(x+110,y+58,x+138,y+64,0xff0a161f);
        LabUi.bar(g,x+110,y+58,28,6,menu.progress(),ProcessingCycle.DURATION,ACCENT);
        // Arrow points toward the result, independent of production progress.
        g.fill(x+139,y+59,x+143,y+63,ACCENT);g.fill(x+143,y+60,x+145,y+62,ACCENT);
        LabUi.bar(g,x+15,y+99,172,5,menu.energy(),20000,UiStyle.ENERGY);
        if(configuration)g.fill(x+207,y+197,x+320,y+198,0xff344b56);
    }
    private void label(GuiGraphics g,String key,int x,int y,int max,int color){LabUi.text(g,font,Component.translatable(key),x,y,max,color);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,12,10,224,UiStyle.TEXT);
        LabUi.fitted(g,font,Component.translatable("pokelab.ui.module_production"),277,10,105,ACCENT,.85f);
        LabUi.section(g,font,12,33,136,Component.translatable("pokelab.ui.inputs"),7,ACCENT);
        label(g,"pokelab.ui.output",151,37,37,ACCENT);
        LabUi.centered(g,font,Component.literal(100*menu.progress()/ProcessingCycle.DURATION+"%"),124,70,42,UiStyle.TEXT);
        label(g,"pokelab.ui.synth_recipe",15,79,172,UiStyle.MUTED);
        LabUi.readout(g,font,LabUi.energy(menu.energy(),20000),15,89,172,ACCENT);
        label(g,"pokelab.synth.buffer",15,118,172,UiStyle.TEXT);
        LabUi.text(g,font,playerInventoryTitle,15,160,172,UiStyle.TEXT);
        if(configuration){
        label(g,"pokelab.automation.faces",207,76,113,UiStyle.MUTED);
        label(g,"pokelab.automation.signal",207,200,113,UiStyle.MUTED);
        LabUi.centered(g,font,Component.translatable(menu.signalPermits()?"pokelab.automation.permitted":"pokelab.automation.blocked"),264,232,113,menu.signalPermits()?0xff79d8bc:0xffe6c46a);
        }else{
            LabUi.section(g,font,206,131,120,Component.translatable("pokelab.ui.cycle_auto"),7,ACCENT);
            LabUi.text(g,font,Component.translatable(menu.automatic()?"pokelab.automation.auto":"pokelab.automation.manual"),211,150,112,UiStyle.TEXT);
        }
    }
}
