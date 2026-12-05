package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.paleontology.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class FossilStationScreen extends AbstractContainerScreen<FossilStationMenu> {
    private Button scan,register;
    private final EmbryoPreview preview=new EmbryoPreview();
    public FossilStationScreen(FossilStationMenu m,Inventory inv,Component title){super(m,inv,title);imageWidth=340;imageHeight=252;inventoryLabelY=154;}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void init(){
        super.init();scan=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.translatable("pokelab.fossil.scan"),b->send(0)).bounds(leftPos+10,topPos+115,179,20).build());
        register=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.translatable("pokelab.fossil.register"),b->send(1)).bounds(leftPos+205,topPos+219,122,20).build());
        LabUi.hint(scan,"pokelab.ui.hint.fossil_scan");LabUi.hint(register,"pokelab.ui.hint.register");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(scan!=null){scan.active=menu.allowed()&&menu.status()!=1&&menu.status()!=2;register.active=menu.allowed()&&menu.result()==FossilReport.COMPLETE&&!menu.registered();}super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos,a=UiStyle.PALEONTOLOGY.accent;
        LabUi.housing(g,x,y,imageWidth,imageHeight,a,23);
        LabUi.panel(g,x+5,y+24,189,121,a);
        LabUi.panel(g,x+5,y+151,189,96,0xff526f7c);
        LabUi.panel(g,x+198,y+24,137,223,a);
        for(int i=0;i<2;i++)LabUi.surface(g,x+20+i*42,y+48,24,24,0xff6a6250,0xff35332e,UiStyle.BODY);
        for(var slot:menu.slots)LabUi.socket(g,x+slot.x,y+slot.y,0xff385765);
        LabUi.bar(g,x+12,y+106,176,5,menu.energy(),20000,UiStyle.ENERGY);
        LabUi.bar(g,x+12,y+80,176,6,menu.progress(),100,a);
        AnalysisDisplay.chamber(g,x+207,y+70,119,84,a);
        if(menu.status()==1)AnalysisDisplay.scan(g,x+207,y+70,119,84,menu.progress(),UiStyle.ENERGY);
        if(menu.result()!=FossilReport.COMPLETE)LabGlyph.draw(g,5,x+259,y+104,a);
        LabUi.surface(g,x+205,y+161,122,46,0xff665c4a,0xff35332e,UiStyle.BODY);
    }
    private void label(GuiGraphics g,String value,int x,int y,int color,int max){LabTypography.fitLeft(g,font,Component.literal(value),x,y,max,color,1f);}
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        int a=UiStyle.PALEONTOLOGY.accent;
        LabUi.heading(g,font,title,8,7,215,UiStyle.TEXT);
        LabUi.fitted(g,font,Component.translatable("pokelab.ui.module_fossil"),280,8,106,a,.85f);
        LabUi.section(g,font,9,26,181,Component.translatable("pokelab.ui.fossil_samples"),5,a);
        LabUi.indicator(g,font,111,53,77,Component.literal(menu.status()==2?tr("pokelab.fossil.paused"):menu.progress()+"%"),menu.status()==2?UiStyle.ENERGY:a);
        LabUi.readout(g,font,LabUi.energy(menu.energy(),20000),12,95,176,UiStyle.ENERGY);
        LabUi.section(g,font,202,26,129,Component.translatable("pokelab.ui.fossil_report"),5,a);
        LabUi.indicator(g,font,205,44,122,Component.literal(menu.allowed()?tr("pokelab.fossil.result."+menu.result()):tr("pokelab.fossil.locked")),menu.result()==FossilReport.COMPLETE?UiStyle.READY:UiStyle.ENERGY);
        if(menu.result()==FossilReport.COMPLETE){
            String species=menu.text(0),path=species.contains(":")?species.substring(species.indexOf(':')+1):species;
            String key="cobblemon.species."+path+".name";
            LabUi.fitted(g,font,Component.literal(net.minecraft.client.resources.language.I18n.exists(key)?tr(key):species),266,60,122,UiStyle.TEXT,1f);
            preview.render(g,species,menu.text(1),"","false",246,91);
            label(g,menu.registered()?tr("pokelab.fossil.known"):tr("pokelab.fossil.reward"),211,169,UiStyle.ENERGY,110);
        }else if(menu.allowed()){
            LabUi.fitted(g,font,Component.translatable(menu.status()==1?"pokelab.ui.scanning":"pokelab.ui.fossil_hint"),266,170,110,UiStyle.MUTED,.85f);
        }
        LabUi.fitted(g,font,Component.translatable("pokelab.fossil.native"),266,191,110,UiStyle.MUTED,.8f);
        label(g,playerInventoryTitle.getString(),12,154,UiStyle.TEXT,176);
    }
}
