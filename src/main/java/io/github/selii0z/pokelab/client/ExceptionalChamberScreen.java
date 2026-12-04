package io.github.selii0z.pokelab.client;

import io.github.selii0z.pokelab.chromatology.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class ExceptionalChamberScreen extends AbstractContainerScreen<ExceptionalChamberMenu>{
    private final Button[] pages=new Button[2],recipes=new Button[3];
    private Button start;
    private static final String PREFIX="pokelab.exceptional.";
    private static final int VIOLET=0xffa77be6;
    public ExceptionalChamberScreen(ExceptionalChamberMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=320;imageHeight=252;inventoryLabelY=160;
    }
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void init(){
        super.init();
        for(int i=0;i<2;i++){
            final int page=i;
            pages[i]=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.literal(Integer.toString(i+1)),b->send(10+page))
                .bounds(leftPos+118+i*25,topPos+27,23,18).tab().build());
        }
        for(int i=0;i<3;i++){
            final int selected=i;
            recipes[i]=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable(PREFIX+"recipe."+i),b->send(20+selected))
                .bounds(leftPos+180,topPos+26+i*20,132,18).tab().build());
        }
        start=addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable(PREFIX+"start"),b->send(0))
            .bounds(leftPos+180,topPos+220,132,22).build());
        start.active=false;
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        for(int i=0;i<2;i++)if(pages[i]!=null)pages[i].active=menu.page()!=i;
        for(int i=0;i<3;i++)if(recipes[i]!=null)recipes[i].active=menu.selection()!=i;
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,VIOLET,19);
        LabUi.panel(g,x+5,y+22,169,134,VIOLET);
        LabUi.panel(g,x+5,y+157,169,91,0xff526f7c);
        LabUi.panel(g,x+178,y+22,137,226,VIOLET);
        for(int i=0;i<54;i++)LabUi.socket(g,x+8+i%9*18,y+52+i/9*18,0xff58426c);
        LabUi.socket(g,x+242,y+149,VIOLET);
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)LabUi.socket(g,x+8+col*18,y+172+row*18,0xff526f7c);
        for(int col=0;col<9;col++)LabUi.socket(g,x+8+col*18,y+230,0xff526f7c);
        LabUi.bar(g,x+184,y+182,124,6,menu.energy(),ExceptionalChamberMenu.CAPACITY,VIOLET);
        // No approved duration yet: never show a fabricated percentage.
        LabUi.bar(g,x+184,y+205,124,6,0,1,VIOLET);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,8,7,300,UiStyle.TEXT);
        LabUi.text(g,font,Component.translatable(PREFIX+"ingredients"),8,32,108,UiStyle.TEXT);
        LabUi.text(g,font,playerInventoryTitle,8,160,160,UiStyle.TEXT);
        var recipe=ExceptionalCrystallizationRules.recipes(120,120,120).get(menu.selection());
        int y=89;
        for(var item:recipe.ingredients()){
            String name=item.item().substring(item.item().indexOf(':')+1).replace('_',' ');
            LabUi.text(g,font,Component.literal(item.count()+" x "+name),184,y,124,UiStyle.TEXT);y+=9;
        }
        LabUi.text(g,font,Component.translatable(PREFIX+"output"),184,153,55,UiStyle.MUTED);
        LabUi.readout(g,font,LabUi.energy(menu.energy(),ExceptionalChamberMenu.CAPACITY),184,171,124,UiStyle.ENERGY);
        LabUi.text(g,font,Component.translatable(PREFIX+"disabled"),184,194,124,UiStyle.MUTED);
    }
}
