package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.chromatology.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class CrystallizerScreen extends AbstractContainerScreen<CrystallizerMenu>{
    private Button start,mode,redstone,recipeFilter;
    private boolean configuration;
    private Button recipeTab,configTab;
    private final ProductionGuide guide=new ProductionGuide(ProductionGuide.recipe("pokelab.crystallizer.purify",CrystallizationRules.Recipe.PURIFY.ticks,CrystallizationRules.Recipe.PURIFY.cost,ProductionGuide.ingredient("pokelab:purified_chromatic_essence",1),ProductionGuide.ingredient("pokelab:raw_chromatic_essence",1),ProductionGuide.ingredient("pokelab:sample_vial",1),ProductionGuide.ingredient("minecraft:amethyst_shard",1)),
        ProductionGuide.recipe("pokelab.crystallizer.crystallize",CrystallizationRules.Recipe.CRYSTALLIZE.ticks,CrystallizationRules.Recipe.CRYSTALLIZE.cost,ProductionGuide.ingredient("pokelab:chromatic_crystal",1),ProductionGuide.ingredient("pokelab:purified_chromatic_essence",2),ProductionGuide.ingredient("pokelab:sample_vial",1),ProductionGuide.ingredient("minecraft:echo_shard",1)),
        ProductionGuide.recipe("pokelab.crystallizer.stabilize",CrystallizationRules.Recipe.STABILIZE.ticks,CrystallizationRules.Recipe.STABILIZE.cost,ProductionGuide.ingredient("pokelab:chromatic_reagent",1),ProductionGuide.ingredient("pokelab:chromatic_crystal",1),ProductionGuide.ingredient("pokelab:sample_vial",1),ProductionGuide.ingredient("pokelab:genetic_reagent",1)));
    private final Button[] faces=new Button[6];
    private static final String[] DIRECTIONS={"down","up","north","south","west","east"};
    public CrystallizerScreen(CrystallizerMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=340;imageHeight=252;inventoryLabelY=154;}
    @Override protected void init(){
        super.init();
        recipeTab=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable("pokelab.ui.process_tab"),b->configuration=false).bounds(leftPos+201,topPos+26,64,18).tab().build());
        configTab=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable("pokelab.ui.config_tab"),b->configuration=true).bounds(leftPos+267,topPos+26,64,18).tab().build());
        start=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable("pokelab.crystallizer.start"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);}).bounds(leftPos+10,topPos+115,86,20).build());
        mode=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable("pokelab.automation.manual"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,1);}).bounds(leftPos+99,topPos+115,90,20).build());
        for(int i=0;i<6;i++){
            final int face=i;faces[i]=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,10+face);}).bounds(leftPos+205,topPos+49+i*20,122,18).build());
        }
        redstone=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,16);}).bounds(leftPos+205,topPos+187,122,20).build());
        recipeFilter=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,17);}).bounds(leftPos+205,topPos+225,122,18).build());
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
        redstone.active=configuration&&menu.canConfigure();redstone.setMessage(Component.translatable("pokelab.automation.redstone."+menu.redstoneMode()));recipeFilter.active=configuration&&menu.canConfigure();recipeFilter.setMessage(Component.translatable("pokelab.automation.filter.crystallizer."+menu.recipeFilter()));}super.render(g,mx,my,dt);renderTooltip(g,mx,my);if(!configuration)guide.tooltip(g,font,mx,my);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.CHROMATIC.accent,23);
        LabUi.panel(g,x+5,y+24,189,121,UiStyle.CHROMATIC.accent);
        LabUi.panel(g,x+5,y+151,189,96,0xff526f7c);
        LabUi.panel(g,x+198,y+24,137,223,UiStyle.CHROMATIC.accent);
        if(!configuration)guide.draw(g,font,x+201,y+49,UiStyle.CHROMATIC.accent);
        for(int i=0;i<3;i++){
            int sx=x+20+i*34;
            LabUi.surface(g,sx-4,y+50,24,24,0xff496572,0xff1a3341,UiStyle.BODY);
        }
        LabUi.surface(g,x+151,y+47,30,30,UiStyle.CHROMATIC.accent,0xff1a3341,UiStyle.BODY);
        for(var slot:menu.slots)LabUi.socket(g,x+slot.x,y+slot.y,slot.index==3?UiStyle.CHROMATIC.accent:0xff385765);
        LabUi.bar(g,x+119,y+59,26,6,menu.progress(),Math.max(1,menu.recipe()==null?1:menu.recipe().ticks),UiStyle.CHROMATIC.accent);
        g.fill(x+145,y+60,x+148,y+64,UiStyle.CHROMATIC.accent);
        g.fill(x+148,y+61,x+150,y+63,UiStyle.CHROMATIC.accent);
        LabUi.bar(g,x+11,y+106,178,5,menu.energy(),CrystallizationRules.CAPACITY,UiStyle.ENERGY);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,8,7,228,UiStyle.TEXT);
        LabUi.fitted(g,font,Component.translatable("pokelab.ui.module_production"),280,8,106,UiStyle.CHROMATIC.accent,.85f);
        LabUi.section(g,font,9,26,181,Component.translatable("pokelab.ui.inputs"),7,UiStyle.CHROMATIC.accent);
        LabUi.centered(g,font,Component.translatable("pokelab.ui.output"),166,40,44,UiStyle.CHROMATIC.accent);
        var recipe=menu.recipe();if(recipe!=null)for(int i=0;i<3;i++)g.drawString(font,Component.literal("x"+recipe.required(i)),20+34*i,73,UiStyle.TEXT,false);
        LabUi.centered(g,font,Component.literal(Math.min(100,100*menu.progress()/Math.max(1,menu.recipe()==null?1:menu.recipe().ticks))+"%"),132,70,30,UiStyle.TEXT);
        LabUi.status(g,font,11,84,178,MachineIndicator.production(menu.allowed(),menu.status(),menu.getSlot(3).hasItem(),menu.ready(),menu.energy(),menu.recipe()==null?0:menu.recipe().cost,menu.automatic(),menu.signalPermits()));
        LabUi.readout(g,font,LabUi.energy(menu.energy(),CrystallizationRules.CAPACITY),11,96,178,UiStyle.ENERGY);
        LabUi.text(g,font,playerInventoryTitle,12,154,176,UiStyle.TEXT);
        if(configuration){
            LabUi.centered(g,font,Component.translatable("pokelab.automation.signal"),266,174,122,UiStyle.MUTED);
            LabUi.indicator(g,font,205,209,122,Component.translatable(menu.signalPermits()?"pokelab.automation.permitted":"pokelab.automation.blocked"),menu.signalPermits()?UiStyle.READY:UiStyle.ENERGY);
        }
    }
}
