package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.paleontology.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class CleanerScreen extends AbstractContainerScreen<CleanerMenu>{
    private Button start,mode,redstone,recipeFilter;
    private final Button[] faces=new Button[6];
    private static final String[] DIRECTIONS={"down","up","north","south","west","east"};
    public CleanerScreen(CleanerMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=320;imageHeight=232;inventoryLabelY=112;}
    @Override protected void init(){
        super.init();start=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.translatable("pokelab.cleaner.start"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);}).bounds(leftPos+8,topPos+70,78,20).build());
        mode=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.translatable("pokelab.automation.manual"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,1);}).bounds(leftPos+90,topPos+70,78,20).build());
        for(int i=0;i<6;i++){
            final int face=i;faces[i]=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,10+face);}).bounds(leftPos+190,topPos+28+i*20,122,18).build());
        }
        redstone=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,16);}).bounds(leftPos+190,topPos+166,122,20).build());
        recipeFilter=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,17);}).bounds(leftPos+190,topPos+208,122,18).build());
        LabUi.hint(start,"pokelab.ui.hint.start");LabUi.hint(mode,"pokelab.ui.hint.mode");
        for(Button face:faces)LabUi.hint(face,"pokelab.ui.hint.face");
        LabUi.hint(redstone,"pokelab.ui.hint.redstone");LabUi.hint(recipeFilter,"pokelab.ui.hint.filter");
        
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){if(start!=null){start.active=menu.allowed()&&menu.status()==0&&menu.ready()&&!menu.automatic();mode.active=menu.canConfigure();mode.setMessage(Component.translatable(menu.automatic()?"pokelab.automation.auto":"pokelab.automation.manual"));
        for(int i=0;i<6;i++){faces[i].active=menu.canConfigure();faces[i].setMessage(Component.translatable("pokelab.automation.face",Component.translatable("pokelab.automation.direction."+DIRECTIONS[i]),Component.translatable("pokelab.automation.role."+menu.faceRole(i))));}
        redstone.active=menu.canConfigure();redstone.setMessage(Component.translatable("pokelab.automation.redstone."+menu.redstoneMode()));recipeFilter.active=menu.canConfigure();recipeFilter.setMessage(Component.translatable("pokelab.automation.filter.cleaner."+menu.recipeFilter()));}super.render(g,mx,my,dt);renderTooltip(g,mx,my);}
    private static void slot(GuiGraphics g,int x,int y){LabUi.socket(g,x,y,0xff385765);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.PALEONTOLOGY.accent,19);
        LabUi.panel(g,x+5,y+20,169,86,UiStyle.PALEONTOLOGY.accent);
        LabUi.panel(g,x+5,y+109,169,imageHeight-114,0xff526f7c);
        LabUi.panel(g,x+180,y+5,135,imageHeight-10,UiStyle.PALEONTOLOGY.accent);
        slot(g,x+27,y+34);LabUi.socket(g,x+133,y+34,UiStyle.PALEONTOLOGY.accent);
        LabUi.bar(g,x+55,y+39,66,6,menu.progress(),CleaningRules.TICKS,UiStyle.PALEONTOLOGY.accent);
        LabUi.bar(g,x+8,y+96,160,6,menu.energy(),CleaningRules.CAPACITY,UiStyle.ENERGY);
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)slot(g,x+8+c*18,y+124+r*18);
        for(int c=0;c<9;c++)slot(g,x+8+c*18,y+182);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.text(g,font,title,8,7,166,UiStyle.TEXT);
        LabUi.text(g,font,playerInventoryTitle,9,112,160,UiStyle.TEXT);
        LabUi.centered(g,font,Component.translatable("pokelab.automation.faces"),251,12,122,0xffdceeea);
        LabUi.centered(g,font,Component.translatable("pokelab.automation.signal"),251,153,122,0xffdceeea);
        LabUi.centered(g,font,Component.translatable(menu.signalPermits()?"pokelab.automation.permitted":"pokelab.automation.blocked"),251,192,122,menu.signalPermits()?0xff79d8bc:0xffe6c46a);
        LabUi.text(g,font,Component.literal(menu.energy()+" / "+CleaningRules.CAPACITY+" FE"),9,22,160,UiStyle.ENERGY);
        LabUi.status(g,font,10,56,158,MachineIndicator.production(menu.allowed(),menu.status(),menu.getSlot(1).hasItem(),menu.ready(),menu.energy(),CleaningRules.COST,menu.automatic(),menu.signalPermits()));
    }
}
