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
    public FossilStationScreen(FossilStationMenu m,Inventory inv,Component title){super(m,inv,title);imageWidth=336;imageHeight=206;inventoryLabelY=112;}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void init(){
        super.init();scan=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.translatable("pokelab.fossil.scan"),b->send(0)).bounds(leftPos+8,topPos+68,132,20).build());
        register=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.translatable("pokelab.fossil.register"),b->send(1)).bounds(leftPos+190,topPos+174,134,20).build());
        LabUi.hint(scan,"pokelab.ui.hint.fossil_scan");LabUi.hint(register,"pokelab.ui.hint.register");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(scan!=null){scan.active=menu.allowed()&&menu.status()!=1&&menu.status()!=2;register.active=menu.allowed()&&menu.result()==FossilReport.COMPLETE&&!menu.registered();}super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.PALEONTOLOGY.accent,19);
        LabUi.panel(g,x+5,y+20,169,86,UiStyle.PALEONTOLOGY.accent);
        LabUi.panel(g,x+5,y+109,169,92,0xff526f7c);
        LabUi.panel(g,x+184,y+20,146,148,UiStyle.PALEONTOLOGY.accent);
        for(int i=0;i<2;i++)LabUi.socket(g,x+24+i*36,y+34,0xff385765);
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)LabUi.socket(g,x+8+c*18,y+124+r*18,0xff385765);
        for(int c=0;c<9;c++)LabUi.socket(g,x+8+c*18,y+182,0xff385765);
        LabUi.bar(g,x+8,y+94,132,7,menu.progress(),100,UiStyle.PALEONTOLOGY.accent);
        AnalysisDisplay.chamber(g,x+202,y+58,108,58,UiStyle.PALEONTOLOGY.accent);
        if(menu.status()==1){
            AnalysisDisplay.scan(g,x+202,y+58,108,58,menu.progress(),0xffe6c46a);
        }
        if(menu.result()!=FossilReport.COMPLETE){
            LabGlyph.draw(g,5,x+248,y+79,UiStyle.PALEONTOLOGY.accent);
        }
        LabUi.bar(g,x+104,y+43,58,4,menu.energy(),20000,UiStyle.ENERGY);
    }
    private void label(GuiGraphics g,String value,int x,int y,int color,int max){g.drawString(font,font.plainSubstrByWidth(value,max),x,y,color,false);}
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,8,8,320,UiStyle.TEXT);LabUi.readout(g,font,LabUi.energy(menu.energy(),20000),10,22,160,UiStyle.ENERGY);
        label(g,menu.status()==2?tr("pokelab.fossil.paused"):menu.progress()+"%",104,54,UiStyle.TEXT,48);
        label(g,menu.allowed()?tr("pokelab.fossil.result."+menu.result()):tr("pokelab.fossil.locked"),190,30,0xffd5e8e4,134);
        if(menu.result()==FossilReport.COMPLETE){
            String species=menu.text(0),path=species.contains(":")?species.substring(species.indexOf(':')+1):species;
            String key="cobblemon.species."+path+".name";
            label(g,net.minecraft.client.resources.language.I18n.exists(key)?tr(key):species,190,45,0xffd5e8e4,134);
            preview.render(g,species,menu.text(1),"","false",236,67);
            label(g,menu.registered()?tr("pokelab.fossil.known"):tr("pokelab.fossil.reward"),190,123,0xffe6c46a,134);
        }
        if(menu.result()!=FossilReport.COMPLETE&&menu.allowed()){
            LabUi.centered(g,font,Component.translatable(menu.status()==1?"pokelab.ui.scanning":"pokelab.ui.fossil_hint"),256,123,133,UiStyle.MUTED);
        }
        label(g,tr("pokelab.fossil.native"),190,148,0xffb0c9cc,134);
        label(g,playerInventoryTitle.getString(),8,112,UiStyle.TEXT,144);
    }
}
