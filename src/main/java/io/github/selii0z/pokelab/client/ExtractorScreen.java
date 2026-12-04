package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.genetics.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class ExtractorScreen extends AbstractContainerScreen<ExtractorMenu>{
    private Button start,mode,redstone,recipeFilter;
    private boolean configuration;
    private Button recipeTab,configTab;
    private final ProductionGuide guide=new ProductionGuide(ProductionGuide.recipe("pokelab.extractor.extract",ExtractionRules.Recipe.EXTRACT.ticks,ExtractionRules.Recipe.EXTRACT.cost,ProductionGuide.ingredient("pokelab:dna_concentrate",1),ProductionGuide.ingredient("pokelab:purified_biomaterial",2),ProductionGuide.ingredient("pokelab:sample_vial",1),ProductionGuide.ingredient("minecraft:echo_shard",1)),
        ProductionGuide.recipe("pokelab.extractor.stabilize",ExtractionRules.Recipe.STABILIZE.ticks,ExtractionRules.Recipe.STABILIZE.cost,ProductionGuide.ingredient("pokelab:genetic_reagent",1),ProductionGuide.ingredient("pokelab:dna_concentrate",1),ProductionGuide.ingredient("pokelab:sample_vial",1),ProductionGuide.ingredient("pokelab:thermal_catalyst",1)));
    private final Button[] faces=new Button[6];
    private static final String[] DIRECTIONS={"down","up","north","south","west","east"};
    public ExtractorScreen(ExtractorMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=320;imageHeight=232;inventoryLabelY=112;}
    @Override protected void init(){
        super.init();
        recipeTab=addRenderableWidget(LabUi.button(UiStyle.GENETICS,Component.translatable("pokelab.ui.process_tab"),b->configuration=false).bounds(leftPos+185,topPos+8,63,18).tab().build());
        configTab=addRenderableWidget(LabUi.button(UiStyle.GENETICS,Component.translatable("pokelab.ui.config_tab"),b->configuration=true).bounds(leftPos+250,topPos+8,64,18).tab().build());
        start=addRenderableWidget(LabUi.button(UiStyle.GENETICS,Component.translatable("pokelab.extractor.start"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);}).bounds(leftPos+8,topPos+70,78,20).build());
        mode=addRenderableWidget(LabUi.button(UiStyle.GENETICS,Component.translatable("pokelab.automation.manual"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,1);}).bounds(leftPos+90,topPos+70,78,20).build());
        for(int i=0;i<6;i++){
            final int face=i;faces[i]=addRenderableWidget(LabUi.button(UiStyle.GENETICS,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,10+face);}).bounds(leftPos+190,topPos+28+i*20,122,18).build());
        }
        redstone=addRenderableWidget(LabUi.button(UiStyle.GENETICS,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,16);}).bounds(leftPos+190,topPos+166,122,20).build());
        recipeFilter=addRenderableWidget(LabUi.button(UiStyle.GENETICS,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,17);}).bounds(leftPos+190,topPos+208,122,18).build());
        LabUi.hint(start,"pokelab.ui.hint.start");LabUi.hint(mode,"pokelab.ui.hint.mode");
        for(Button face:faces)LabUi.hint(face,"pokelab.ui.hint.face");
        LabUi.hint(redstone,"pokelab.ui.hint.redstone");LabUi.hint(recipeFilter,"pokelab.ui.hint.filter");
        LabUi.hint(recipeTab,"pokelab.ui.hint.recipes");LabUi.hint(configTab,"pokelab.ui.hint.settings");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){if(start!=null){recipeTab.active=configuration;configTab.active=!configuration;
        for(Button face:faces)face.visible=configuration;
        redstone.visible=configuration;recipeFilter.visible=configuration;
        start.active=menu.allowed()&&menu.status()==0&&menu.ready()&&!menu.automatic();mode.active=menu.canConfigure();mode.setMessage(Component.translatable(menu.automatic()?"pokelab.automation.auto":"pokelab.automation.manual"));
        for(int i=0;i<6;i++){faces[i].active=configuration&&menu.canConfigure();faces[i].setMessage(Component.translatable("pokelab.automation.face",Component.translatable("pokelab.automation.direction."+DIRECTIONS[i]),Component.translatable("pokelab.automation.role."+menu.faceRole(i))));}
        redstone.active=configuration&&menu.canConfigure();redstone.setMessage(Component.translatable("pokelab.automation.redstone."+menu.redstoneMode()));recipeFilter.active=configuration&&menu.canConfigure();recipeFilter.setMessage(Component.translatable("pokelab.automation.filter.extractor."+menu.recipeFilter()));}super.render(g,mx,my,dt);renderTooltip(g,mx,my);if(!configuration)guide.tooltip(g,font,mx,my);}
    private static void slot(GuiGraphics g,int x,int y){LabUi.socket(g,x,y,0xff385765);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.GENETICS.accent,19);
        LabUi.panel(g,x+5,y+20,169,86,UiStyle.GENETICS.accent);
        LabUi.panel(g,x+5,y+109,169,imageHeight-114,0xff526f7c);
        LabUi.panel(g,x+180,y+5,135,imageHeight-10,UiStyle.GENETICS.accent);
        if(!configuration)guide.draw(g,font,x+180,y+34,UiStyle.GENETICS.accent);
        for(int i=0;i<3;i++)slot(g,x+17+29*i,y+34);LabUi.socket(g,x+140,y+34,UiStyle.GENETICS.accent);
        LabUi.bar(g,x+108,y+39,26,6,menu.progress(),Math.max(1,menu.recipe()==null?1:menu.recipe().ticks),UiStyle.GENETICS.accent);
        g.fill(x+134,y+40,x+137,y+44,UiStyle.GENETICS.accent);
        g.fill(x+136,y+41,x+138,y+43,UiStyle.GENETICS.accent);
        LabUi.bar(g,x+8,y+96,160,6,menu.energy(),ExtractionRules.CAPACITY,UiStyle.ENERGY);
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)slot(g,x+8+c*18,y+124+r*18);
        for(int c=0;c<9;c++)slot(g,x+8+c*18,y+182);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.text(g,font,title,8,7,166,UiStyle.TEXT);
        LabUi.text(g,font,playerInventoryTitle,9,112,160,UiStyle.TEXT);
        if(configuration){
            LabUi.centered(g,font,Component.translatable("pokelab.automation.signal"),251,153,122,UiStyle.TEXT);
            LabUi.centered(g,font,Component.translatable(menu.signalPermits()?"pokelab.automation.permitted":"pokelab.automation.blocked"),251,192,122,menu.signalPermits()?0xff79d8bc:0xffe6c46a);
        }
        LabUi.text(g,font,Component.literal(menu.energy()+" / "+ExtractionRules.CAPACITY+" FE"),9,22,160,UiStyle.ENERGY);
        var recipe=menu.recipe();
        if(recipe!=null)for(int i=0;i<3;i++)g.drawString(font,Component.literal("x"+recipe.required(i)),17+29*i,51,UiStyle.TEXT,false);
        LabUi.centered(g,font,Component.literal(Math.min(100,100*menu.progress()/Math.max(1,menu.recipe()==null?1:menu.recipe().ticks))+"%"),121,51,28,UiStyle.MUTED);
        LabUi.status(g,font,10,61,158,MachineIndicator.production(menu.allowed(),menu.status(),menu.getSlot(3).hasItem(),menu.ready(),menu.energy(),menu.recipe()==null?0:menu.recipe().cost,menu.automatic(),menu.signalPermits()));
    }
}
