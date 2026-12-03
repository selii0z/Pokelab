package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.research.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import java.util.Locale;

public final class JournalScreen extends AbstractContainerScreen<JournalMenu>{
    private Button prev,next,observations,technologies;
    public JournalScreen(JournalMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=308;imageHeight=220;}
    private Button button(String key,int x,int y,int w,int id){
        return addRenderableWidget(Button.builder(Component.translatable(key),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}).bounds(leftPos+x,topPos+y,w,20).build());
    }
    @Override protected void init(){
        super.init();observations=button("pokelab.journal.observations",10,48,140,2);technologies=button("pokelab.journal.technologies",158,48,140,3);
        prev=button("pokelab.journal.previous",10,191,70,0);next=button("pokelab.journal.next",228,191,70,1);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(prev!=null){prev.active=menu.page()>0;next.active=menu.page()+1<JournalRules.pages(menu.count());observations.active=menu.tab()!=0;technologies.active=menu.tab()!=1;}
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+imageWidth,y+imageHeight,0xff293a43);
        g.fill(x+2,y+2,x+imageWidth-2,y+imageHeight-2,0xff11262d);
        g.fill(x+10,y+23,x+298,y+44,0xff25444c);
        for(int i=0;i<JournalRules.ROWS;i++){
            int sy=y+78+i*17;g.fill(x+10,sy,x+298,sy+16,i%2==0?0xff203b42:0xff19333b);
        }
    }
    private void line(GuiGraphics g,String value,int x,int y,int color,int max){g.drawString(font,font.plainSubstrByWidth(value,max),x,y,color,false);}
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    private String speciesName(String id){
        if(id.indexOf('…')>=0)return id;
        String path=id.contains(":")?id.substring(id.indexOf(':')+1):id;
        String key="cobblemon.species."+path+".name";
        return net.minecraft.client.resources.language.I18n.exists(key)?tr(key):id;
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        line(g,title.getString(),10,9,0xffd5f3ec,288);
        line(g,tr("pokelab.journal.level",menu.level()),14,30,0xffa5e3d4,70);
        line(g,"XP: "+menu.xp(),91,30,0xffd0e7e4,100);
        line(g,"PR: "+menu.points(),200,30,0xffedcc78,94);
        for(int i=0;i<JournalRules.ROWS;i++){
            String name=menu.name(i);if(name.isEmpty())continue;
            int y=82+i*17,state=menu.state(i);
            if(menu.tab()==0){
                line(g,speciesName(name),15,y,0xffdceeea,126);
                line(g,state==0?tr("pokelab.journal.legacy"):tr("pokelab.journal.scans",menu.scans(i)),147,y,0xff9ec6c5,77);
                line(g,state==0?"—":tr("pokelab.journal.range",menu.min(i),menu.max(i)),230,y,0xffb3d3dd,64);
            }else{
                String key="pokelab.technology."+name.toLowerCase(Locale.ROOT);
                line(g,net.minecraft.client.resources.language.I18n.exists(key)?tr(key):name,15,y,0xffdceeea,170);
                line(g,tr(state==2?"pokelab.journal.known":state==3?"pokelab.journal.available":"pokelab.journal.locked"),197,y,state==2?0xff6edcb5:state==3?0xffe6c46a:0xff9aafb6,97);
            }
        }
        if(menu.count()==0)line(g,tr("pokelab.journal.empty"),15,82,0xffa4c4c6,276);
        String footer=tr("pokelab.journal.page",menu.page()+1,JournalRules.pages(menu.count()));
        g.drawCenteredString(font,Component.literal(footer),154,197,0xffc7e9df);
        line(g,menu.tab()==0?tr("pokelab.journal.total",menu.count()):tr("pokelab.journal.known_total",menu.known(),menu.count()),10,179,0xffa5d6cb,288);
    }
}
