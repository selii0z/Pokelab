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
    public SpectrometerScreen(SpectrometerMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=340;imageHeight=252;}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    private Button add(String label,int x,int y,int w,int id){return addRenderableWidget(LabUi.button(UiStyle.CHROMATIC,Component.translatable(label),b->send(id)).bounds(leftPos+x,topPos+y,w,18).build());}
    @Override protected void init(){
        super.init();for(int i=0;i<6;i++)party[i]=add(Integer.toString(i+1),10+54*i,29,52,i);
        start=add("pokelab.chromatic.start",174,213,156,10);cancel=add("pokelab.chromatic.cancel",10,213,156,11);
        for(Button b:party)LabUi.hint(b,"pokelab.ui.hint.party");LabUi.hint(start,"pokelab.ui.hint.chromatic");LabUi.hint(cancel,"pokelab.ui.hint.cancel");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(start!=null){for(int i=0;i<6;i++)party[i].active=!menu.running()&&menu.occupied(i)&&menu.slot()!=i;
            start.active=menu.ready();cancel.active=menu.running();}
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.CHROMATIC.accent,24);
        LabUi.panel(g,x+7,y+50,326,23,0xff526f7c);
        LabUi.panel(g,x+7,y+235,326,12,UiStyle.CHROMATIC.accent);
        LabUi.panel(g,x+8,y+78,158,103,UiStyle.RESEARCH.accent);LabUi.panel(g,x+174,y+78,158,103,UiStyle.CHROMATIC.accent);
        AnalysisDisplay.chamber(g,x+15,y+99,144,75,UiStyle.RESEARCH.accent);
        AnalysisDisplay.chamber(g,x+181,y+99,144,75,UiStyle.CHROMATIC.accent);
        if(menu.species().isEmpty())LabGlyph.draw(g,1,x+79,y+126,0xff536f89);
        if(!menu.shiny())LabGlyph.draw(g,4,x+245,y+126,0xff675883);
        LabUi.bar(g,x+10,y+189,320,7,menu.progress(),ChromaticLog.TICKS,UiStyle.CHROMATIC.accent);
        if(menu.running())AnalysisDisplay.scan(g,x+181,y+99,144,75,menu.progress(),0xffcfb3ed);
    }
    private void line(GuiGraphics g,String value,int x,int y,int color,int max){LabTypography.fitLeft(g,font,Component.literal(value),x,y,max,color,1f);}
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,10,9,320,0xffd6eeea);
        String species=menu.species(),path=species.contains(":")?species.substring(species.indexOf(':')+1):species,key="cobblemon.species."+path+".name";
        line(g,species.isEmpty()?tr("pokelab.chromatic.choose"):net.minecraft.client.resources.language.I18n.exists(key)?tr(key):species,12,57,UiStyle.TEXT,150);
        String form=VariantLog.STANDARD.equals(menu.form())?"":menu.form();
        line(g,form.isEmpty()?tr("pokelab.biology.standard"):form,178,57,UiStyle.MUTED,150);
        LabUi.section(g,font,12,80,150,Component.translatable("pokelab.chromatic.normal"),4,UiStyle.RESEARCH.accent);LabUi.section(g,font,178,80,150,Component.translatable("pokelab.chromatic.shiny"),4,UiStyle.CHROMATIC.accent);
        if(!species.isEmpty()){normal.render(g,species,form,"","false",67,114);if(menu.shiny())shiny.render(g,species,form,"","true",233,114);}
        line(g,menu.running()?tr("pokelab.chromatic.scanning")+" "+(100*menu.progress()/ChromaticLog.TICKS)+"%":menu.result()!=0?tr("pokelab.chromatic.result."+menu.result()):menu.known()?tr("pokelab.chromatic.result.3"):menu.shiny()?tr("pokelab.chromatic.ready"):tr("pokelab.chromatic.need_shiny"),10,200,UiStyle.TEXT,320);
        line(g,tr("pokelab.chromatic.collection",menu.speciesCount(),menu.formCount()),10,237,UiStyle.CHROMATIC.accent,320);
    }
}
