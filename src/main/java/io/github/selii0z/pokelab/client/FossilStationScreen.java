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
    public FossilStationScreen(FossilStationMenu m,Inventory inv,Component title){super(m,inv,title);imageWidth=308;imageHeight=206;inventoryLabelY=112;}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void init(){
        super.init();scan=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.translatable("pokelab.fossil.scan"),b->send(0)).bounds(leftPos+8,topPos+68,132,20).build());
        register=addRenderableWidget(LabUi.button(UiStyle.PALEONTOLOGY,Component.translatable("pokelab.fossil.register"),b->send(1)).bounds(leftPos+168,topPos+174,132,20).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(scan!=null){scan.active=menu.allowed()&&menu.status()!=1&&menu.status()!=2;register.active=menu.allowed()&&menu.result()==FossilReport.COMPLETE&&!menu.registered();}super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;g.fill(x,y,x+308,y+206,0xff293a43);LabUi.frame(g,x,y,imageWidth,imageHeight,UiStyle.PALEONTOLOGY.accent);g.fill(x+2,y+2,x+306,y+204,0xffd0d5d4);g.fill(x+160,y+22,x+300,y+168,0xff20343c);
        for(int i=0;i<2;i++)g.fill(x+23+i*36,y+33,x+41+i*36,y+51,0xff657880);
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)g.fill(x+7+c*18,y+123+r*18,x+25+c*18,y+141+r*18,0xff87989c);
        for(int c=0;c<9;c++)g.fill(x+7+c*18,y+181,x+25+c*18,y+199,0xff87989c);
        LabUi.bar(g,x+8,y+94,132,7,menu.progress(),100,UiStyle.PALEONTOLOGY.accent);
        if(menu.status()==1){int beam=menu.progress()%20*72/20;g.fill(x+17,y+27+beam/5,x+101,y+28+beam/5,0xff64e0c3);}
    }
    private void label(GuiGraphics g,String value,int x,int y,int color,int max){g.drawString(font,font.plainSubstrByWidth(value,max),x,y,color,false);}
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        label(g,title.getString(),8,8,0xff263c46,292);label(g,menu.energy()+" / 20000 FE",8,22,0xff263c46,145);
        label(g,menu.status()==2?tr("pokelab.fossil.paused"):menu.progress()+"%",104,54,0xff263c46,48);
        label(g,menu.allowed()?tr("pokelab.fossil.result."+menu.result()):tr("pokelab.fossil.locked"),168,30,0xffd5e8e4,124);
        if(menu.result()==FossilReport.COMPLETE){
            String species=menu.text(0),path=species.contains(":")?species.substring(species.indexOf(':')+1):species;
            String key="cobblemon.species."+path+".name";
            label(g,net.minecraft.client.resources.language.I18n.exists(key)?tr(key):species,168,45,0xffd5e8e4,124);
            preview.render(g,species,menu.text(1),"","false",210,60);
            label(g,menu.registered()?tr("pokelab.fossil.known"):tr("pokelab.fossil.reward"),168,112,0xffe6c46a,124);
        }
        label(g,tr("pokelab.fossil.native"),168,148,0xffb0c9cc,124);
        label(g,playerInventoryTitle.getString(),8,112,0xff263c46,144);
    }
}
