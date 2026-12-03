package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.chromatology.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class CrystallizerScreen extends AbstractContainerScreen<CrystallizerMenu>{
    private Button start,mode,redstone,recipeFilter;
    private final Button[] faces=new Button[6];
    private static final String[] DIRECTIONS={"down","up","north","south","west","east"};
    public CrystallizerScreen(CrystallizerMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=296;imageHeight=232;inventoryLabelY=112;}
    @Override protected void init(){
        super.init();start=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable("pokelab.crystallizer.start"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);}).bounds(leftPos+8,topPos+70,78,20).build());
        mode=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable("pokelab.automation.manual"),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,1);}).bounds(leftPos+90,topPos+70,78,20).build());
        for(int i=0;i<6;i++){
            final int face=i;faces[i]=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,10+face);}).bounds(leftPos+182,topPos+28+i*20,106,18).build());
        }
        redstone=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,16);}).bounds(leftPos+182,topPos+166,106,20).build());
        recipeFilter=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.empty(),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,17);}).bounds(leftPos+182,topPos+208,106,18).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){if(start!=null){start.active=menu.allowed()&&menu.status()==0&&menu.ready()&&!menu.automatic();mode.active=menu.canConfigure();mode.setMessage(Component.translatable(menu.automatic()?"pokelab.automation.auto":"pokelab.automation.manual"));
        for(int i=0;i<6;i++){faces[i].active=menu.canConfigure();faces[i].setMessage(Component.translatable("pokelab.automation.face",Component.translatable("pokelab.automation.direction."+DIRECTIONS[i]),Component.translatable("pokelab.automation.role."+menu.faceRole(i))));}
        redstone.active=menu.canConfigure();redstone.setMessage(Component.translatable("pokelab.automation.redstone."+menu.redstoneMode()));recipeFilter.active=menu.canConfigure();recipeFilter.setMessage(Component.translatable("pokelab.automation.filter.crystallizer."+menu.recipeFilter()));}super.render(g,mx,my,dt);renderTooltip(g,mx,my);}
    private static void slot(GuiGraphics g,int x,int y){g.fill(x-1,y-1,x+17,y+17,0xff60747a);g.fill(x,y,x+16,y+16,0xff9aafb1);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;g.fill(x,y,x+296,y+232,0xff293a43);LabUi.frame(g,x,y,imageWidth,imageHeight,UiStyle.CHROMATIC.accent);g.fill(x+2,y+2,x+174,y+230,0xffd0d5d4);g.fill(x+178,y+2,x+294,y+230,0xff203740);
        g.fill(x+6,y+20,x+170,y+106,0xffb5c5c6);for(int i=0;i<3;i++)slot(g,x+17+29*i,y+34);slot(g,x+140,y+34);
        LabUi.bar(g,x+108,y+39,26,6,menu.progress(),Math.max(1,menu.recipe()==null?1:menu.recipe().ticks),UiStyle.CHROMATIC.accent);
        LabUi.bar(g,x+8,y+96,160,6,menu.energy(),CrystallizationRules.CAPACITY,UiStyle.ENERGY);
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)slot(g,x+8+c*18,y+124+r*18);
        for(int c=0;c<9;c++)slot(g,x+8+c*18,y+182);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        super.renderLabels(g,mx,my);
        g.drawCenteredString(font,Component.translatable("pokelab.automation.faces"),235,12,0xffdceeea);
        g.drawCenteredString(font,Component.translatable("pokelab.automation.signal"),235,153,0xffdceeea);
        g.drawCenteredString(font,Component.translatable(menu.signalPermits()?"pokelab.automation.permitted":"pokelab.automation.blocked"),235,192,menu.signalPermits()?0xff79d8bc:0xffe6c46a);
        g.drawString(font,Component.literal(menu.energy()+" FE"),9,22,0xff263c46,false);
        var recipe=menu.recipe();
        if(recipe!=null)for(int i=0;i<3;i++)g.drawString(font,Component.literal("x"+recipe.required(i)),17+29*i,51,0xff263c46,false);
        String key=!menu.allowed()?"pokelab.crystallizer.locked":menu.status()==2?"pokelab.fossil.paused":menu.status()==1?"pokelab.crystallizer.working":recipe==null?"pokelab.crystallizer.ready":switch(recipe){case PURIFY->"pokelab.crystallizer.purify";case CRYSTALLIZE->"pokelab.crystallizer.crystallize";case STABILIZE->"pokelab.crystallizer.stabilize";};
        g.drawCenteredString(font,Component.translatable(key),88,61,0xff263c46);
    }
}
