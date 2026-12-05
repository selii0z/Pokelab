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
    public CleanerScreen(CleanerMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=340;imageHeight=252;inventoryLabelY=154;}
    @Override protected void init(){
        super.init();start=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.translatable("pokelab.cleaner.start"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);}).bounds(leftPos+10,topPos+115,86,20).build());
        mode=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.translatable("pokelab.automation.manual"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,1);}).bounds(leftPos+99,topPos+115,90,20).build());
        for(int i=0;i<6;i++){
            final int face=i;faces[i]=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,10+face);}).bounds(leftPos+205,topPos+49+i*20,122,18).build());
        }
        redstone=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,16);}).bounds(leftPos+205,topPos+187,122,20).build());
        recipeFilter=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,17);}).bounds(leftPos+205,topPos+225,122,18).build());
        LabUi.hint(start,"pokelab.ui.hint.start");LabUi.hint(mode,"pokelab.ui.hint.mode");
        for(Button face:faces)LabUi.hint(face,"pokelab.ui.hint.face");
        LabUi.hint(redstone,"pokelab.ui.hint.redstone");LabUi.hint(recipeFilter,"pokelab.ui.hint.filter");
        
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){if(start!=null){start.active=menu.allowed()&&menu.status()==0&&menu.ready()&&!menu.automatic();mode.active=menu.canConfigure();mode.setMessage(Component.translatable(menu.automatic()?"pokelab.automation.auto":"pokelab.automation.manual"));
        for(int i=0;i<6;i++){faces[i].active=menu.canConfigure();faces[i].setMessage(Component.translatable("pokelab.automation.face",Component.translatable("pokelab.automation.direction."+DIRECTIONS[i]),Component.translatable("pokelab.automation.role."+menu.faceRole(i))));}
        redstone.active=menu.canConfigure();redstone.setMessage(Component.translatable("pokelab.automation.redstone."+menu.redstoneMode()));recipeFilter.active=menu.canConfigure();recipeFilter.setMessage(Component.translatable("pokelab.automation.filter.cleaner."+menu.recipeFilter()));}super.render(g,mx,my,dt);renderTooltip(g,mx,my);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos,a=UiStyle.PALEONTOLOGY.accent;
        LabUi.housing(g,x,y,imageWidth,imageHeight,a,23);
        LabUi.panel(g,x+5,y+24,189,121,a);
        LabUi.panel(g,x+5,y+151,189,96,0xff526f7c);
        LabUi.panel(g,x+198,y+24,137,223,a);
        LabUi.surface(g,x+23,y+48,26,26,0xff665c4a,0xff35332e,UiStyle.BODY);
        LabUi.surface(g,x+148,y+48,26,26,a,0xff35332e,UiStyle.BODY);
        for(var slot:menu.slots)LabUi.socket(g,x+slot.x,y+slot.y,0xff385765);
        LabUi.bar(g,x+57,y+58,82,7,menu.progress(),CleaningRules.TICKS,a);
        LabUi.bar(g,x+11,y+106,178,5,menu.energy(),CleaningRules.CAPACITY,UiStyle.ENERGY);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        int a=UiStyle.PALEONTOLOGY.accent;
        LabUi.heading(g,font,title,8,7,217,UiStyle.TEXT);
        LabUi.fitted(g,font,Component.translatable("pokelab.ui.module_fossil"),280,8,106,a,.85f);
        LabUi.section(g,font,9,26,181,Component.translatable("pokelab.ui.fossil_cleaning"),5,a);
        LabUi.section(g,font,202,26,129,Component.translatable("pokelab.automation.faces"),7,a);
        LabUi.centered(g,font,Component.literal(100*menu.progress()/CleaningRules.TICKS+"%"),98,70,82,UiStyle.TEXT);
        LabUi.status(g,font,11,84,178,MachineIndicator.production(menu.allowed(),menu.status(),menu.getSlot(1).hasItem(),menu.ready(),menu.energy(),CleaningRules.COST,menu.automatic(),menu.signalPermits()));
        LabUi.readout(g,font,LabUi.energy(menu.energy(),CleaningRules.CAPACITY),11,96,178,UiStyle.ENERGY);
        LabUi.text(g,font,playerInventoryTitle,12,154,176,UiStyle.TEXT);
        LabUi.centered(g,font,Component.translatable("pokelab.automation.signal"),266,174,122,UiStyle.MUTED);
        LabUi.indicator(g,font,205,209,122,Component.translatable(menu.signalPermits()?"pokelab.automation.permitted":"pokelab.automation.blocked"),menu.signalPermits()?UiStyle.READY:UiStyle.ENERGY);
    }
}
