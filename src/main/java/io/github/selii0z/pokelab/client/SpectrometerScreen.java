package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.chromatology.*;
import io.github.selii0z.pokelab.research.VariantLog;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class SpectrometerScreen extends AbstractContainerScreen<SpectrometerMenu>{
    private final Button[] party=new Button[6];
    private final EmbryoPreview normal=new EmbryoPreview(),shiny=new EmbryoPreview();
    private Button start,cancel;
    public SpectrometerScreen(SpectrometerMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=308;imageHeight=224;}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    private Button add(String label,int x,int y,int w,int id){return addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable(label),b->send(id)).bounds(leftPos+x,topPos+y,w,18).build());}
    @Override protected void init(){
        super.init();for(int i=0;i<6;i++)party[i]=add(Integer.toString(i+1),10+48*i,28,44,i);
        start=add("pokelab.chromatic.start",158,178,140,10);cancel=add("pokelab.chromatic.cancel",10,178,140,11);
        for(Button b:party)LabUi.hint(b,"pokelab.ui.hint.party");LabUi.hint(start,"pokelab.ui.hint.chromatic");LabUi.hint(cancel,"pokelab.ui.hint.cancel");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(start!=null){for(int i=0;i<6;i++)party[i].active=!menu.running()&&menu.occupied(i)&&menu.slot()!=i;
            start.active=menu.ready();cancel.active=menu.running();}
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.CHROMATIC.accent);
        LabUi.panel(g,x+7,y+47,294,15,0xff526f7c);
        LabUi.panel(g,x+7,y+198,294,21,UiStyle.CHROMATIC.accent);
        LabUi.panel(g,x+10,y+65,140,82,UiStyle.RESEARCH.accent);LabUi.panel(g,x+158,y+65,140,82,UiStyle.CHROMATIC.accent);
        AnalysisDisplay.chamber(g,x+17,y+84,126,56,UiStyle.RESEARCH.accent);
        AnalysisDisplay.chamber(g,x+165,y+84,126,56,UiStyle.CHROMATIC.accent);
        if(menu.species().isEmpty())LabGlyph.draw(g,1,x+72,y+103,0xff536f89);
        if(!menu.shiny())LabGlyph.draw(g,4,x+220,y+103,0xff675883);
        LabUi.bar(g,x+10,y+157,288,7,menu.progress(),ChromaticLog.TICKS,UiStyle.CHROMATIC.accent);
        if(menu.running())AnalysisDisplay.scan(g,x+165,y+84,126,56,menu.progress(),0xffcfb3ed);
    }
    private void line(GuiGraphics g,String value,int x,int y,int color,int max){g.drawString(font,font.plainSubstrByWidth(value,max),x,y,color,false);}
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,10,9,288,0xffd6eeea);
        String species=menu.species(),path=species.contains(":")?species.substring(species.indexOf(':')+1):species,key="cobblemon.species."+path+".name";
        line(g,species.isEmpty()?tr("pokelab.chromatic.choose"):net.minecraft.client.resources.language.I18n.exists(key)?tr(key):species,10,50,0xffd6eeea,150);
        String form=VariantLog.STANDARD.equals(menu.form())?"":menu.form();
        line(g,form.isEmpty()?tr("pokelab.biology.standard"):form,163,50,0xffa5d6cb,135);
        line(g,tr("pokelab.chromatic.normal"),17,72,0xffb7cfd5,126);line(g,tr("pokelab.chromatic.shiny"),165,72,0xffd6b8ee,126);
        if(!species.isEmpty()){normal.render(g,species,form,"","false",60,91);if(menu.shiny())shiny.render(g,species,form,"","true",208,91);}
        line(g,menu.running()?tr("pokelab.chromatic.scanning")+" "+(100*menu.progress()/ChromaticLog.TICKS)+"%":menu.result()!=0?tr("pokelab.chromatic.result."+menu.result()):menu.known()?tr("pokelab.chromatic.result.3"):menu.shiny()?tr("pokelab.chromatic.ready"):tr("pokelab.chromatic.need_shiny"),10,167,0xffd6eeea,288);
        line(g,tr("pokelab.chromatic.collection",menu.speciesCount(),menu.formCount()),10,207,0xffd6b8ee,288);
    }
}
