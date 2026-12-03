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
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(start!=null){for(int i=0;i<6;i++)party[i].active=!menu.running()&&menu.occupied(i)&&menu.slot()!=i;
            start.active=menu.ready();cancel.active=menu.running();}
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;g.fill(x,y,x+308,y+224,0xff293a43);LabUi.frame(g,x,y,imageWidth,imageHeight,UiStyle.CHROMATIC.accent);g.fill(x+2,y+2,x+306,y+222,0xff11262d);
        g.fill(x+10,y+65,x+150,y+147,0xff203740);g.fill(x+158,y+65,x+298,y+147,0xff2b354b);
        LabUi.bar(g,x+10,y+157,288,7,menu.progress(),ChromaticLog.TICKS,UiStyle.CHROMATIC.accent);
        if(menu.running()){int beam=menu.progress()%20*52/20;g.fill(x+165,y+89+beam,x+291,y+90+beam,0xffcfb3ed);}
    }
    private void line(GuiGraphics g,String value,int x,int y,int color,int max){g.drawString(font,font.plainSubstrByWidth(value,max),x,y,color,false);}
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        line(g,title.getString(),10,9,0xffd6eeea,288);
        String species=menu.species(),path=species.contains(":")?species.substring(species.indexOf(':')+1):species,key="cobblemon.species."+path+".name";
        line(g,species.isEmpty()?tr("pokelab.chromatic.choose"):net.minecraft.client.resources.language.I18n.exists(key)?tr(key):species,10,50,0xffd6eeea,150);
        String form=VariantLog.STANDARD.equals(menu.form())?"":menu.form();
        line(g,form.isEmpty()?tr("pokelab.biology.standard"):form,163,50,0xffa5d6cb,135);
        line(g,tr("pokelab.chromatic.normal"),17,72,0xffb7cfd5,126);line(g,tr("pokelab.chromatic.shiny"),165,72,0xffd6b8ee,126);
        if(!species.isEmpty()){normal.render(g,species,form,"","false",60,95);if(menu.shiny())shiny.render(g,species,form,"","true",208,95);}
        line(g,menu.running()?tr("pokelab.chromatic.scanning"):menu.result()!=0?tr("pokelab.chromatic.result."+menu.result()):menu.known()?tr("pokelab.chromatic.result.3"):menu.shiny()?tr("pokelab.chromatic.ready"):tr("pokelab.chromatic.need_shiny"),10,167,0xffd6eeea,288);
        line(g,tr("pokelab.chromatic.collection",menu.speciesCount(),menu.formCount()),10,207,0xffd6b8ee,288);
    }
}
