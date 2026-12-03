package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.research.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import java.util.Locale;

public final class JournalScreen extends AbstractContainerScreen<JournalMenu>{
    private Button prev,next,observations,technologies,unlock,missions;
    private final Button[] claims=new Button[Mission.values().length];
    private final Button[] nodes=new Button[5];
    public JournalScreen(JournalMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=340;imageHeight=232;}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    private Button button(String key,int x,int y,int w,int id){
        return addRenderableWidget(Button.builder(Component.translatable(key),b->send(id)).bounds(leftPos+x,topPos+y,w,20).build());
    }
    private ResearchBranch branch(){return ResearchBranch.at(menu.page());}
    @Override protected void init(){
        super.init();observations=button("pokelab.journal.observations",10,48,100,2);technologies=button("pokelab.journal.tree",120,48,100,3);missions=button("pokelab.mission.tab",230,48,100,4);
        prev=button("pokelab.journal.previous",10,205,70,0);next=button("pokelab.journal.next",260,205,70,1);
        for(int i=0;i<nodes.length;i++){
            int index=i;
            nodes[i]=addRenderableWidget(Button.builder(Component.empty(),b->{
                if(menu.tab()==1&&index<branch().nodes.size())send(JournalRules.SELECT_BASE+branch().nodes.get(index).ordinal());
            }).bounds(leftPos+19,topPos+89+i*22,137,19).build());
        }
        for(int i=0;i<claims.length;i++)claims[i]=button("pokelab.mission.claim",249,75+i*20,79,100+i);
        unlock=addRenderableWidget(Button.builder(Component.translatable("pokelab.journal.unlock"),b->send(JournalRules.UNLOCK_BASE+menu.selected().ordinal())).bounds(leftPos+176,topPos+177,146,20).build());
    }
    private int pageCount(){return menu.tab()==0?JournalRules.pages(menu.count()):menu.tab()==1?ResearchBranch.values().length:1;}
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(prev!=null){
            boolean tree=menu.tab()==1;
            prev.active=menu.page()>0;next.active=menu.page()+1<pageCount();observations.active=menu.tab()!=0;technologies.active=!tree;missions.active=menu.tab()!=2;
            for(int i=0;i<claims.length;i++){claims[i].visible=menu.tab()==2;claims[i].active=menu.tab()==2&&menu.state(i)==3;claims[i].setMessage(Component.translatable(menu.state(i)==2?"pokelab.mission.claimed":"pokelab.mission.claim"));}
            for(int i=0;i<nodes.length;i++){
                Button b=nodes[i];b.visible=tree&&i<branch().nodes.size();
                if(b.visible){Technology t=branch().nodes.get(i);b.setMessage(Component.literal(font.plainSubstrByWidth(tech(t),129)));b.active=t!=menu.selected();}
            }
            unlock.visible=tree;unlock.active=tree&&menu.eligibility(menu.selected())==ResearchProfile.Result.UNLOCKED;
        }
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    private int color(Technology t){return switch(menu.eligibility(t)){case ALREADY_UNLOCKED->0xff6edcb5;case UNLOCKED->0xffe6c46a;default->0xff748890;};}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+imageWidth,y+imageHeight,0xff293a43);
        g.fill(x+2,y+2,x+imageWidth-2,y+imageHeight-2,0xff11262d);
        g.fill(x+10,y+23,x+330,y+44,0xff25444c);
        if(menu.tab()==0){
            for(int i=0;i<JournalRules.ROWS;i++){
                int sy=y+78+i*17;g.fill(x+10,sy,x+330,sy+16,i%2==0?0xff203b42:0xff19333b);
            }
        }else if(menu.tab()==2){
            for(int i=0;i<claims.length;i++){
                int sy=y+75+i*20;Mission mission=Mission.values()[i];
                g.fill(x+10,sy,x+330,sy+19,0xff203b42);
                g.fill(x+155,sy+13,x+237,sy+17,0xff13272c);
                g.fill(x+155,sy+13,x+155+82*Math.min(mission.target,Math.max(0,menu.scans(i)))/mission.target,sy+17,menu.state(i)==2?0xff648c86:0xff6edcb5);
            }
        }else{
            g.fill(x+168,y+73,x+330,y+201,0xff203b42);
            var list=branch().nodes;
            for(int i=0;i<list.size();i++){
                Technology t=list.get(i);int cy=y+98+i*22;
                g.fill(x+11,cy-5,x+16,cy+5,color(t));
                if(t==menu.selected())g.fill(x+17,cy-11,x+158,cy+11,0xffc7b067);
                for(Technology p:t.prerequisites){
                    int j=list.indexOf(p);if(j<0||j>=i)continue;
                    int py=y+98+j*22,lane=x+5+(i%3)*2;
                    g.fill(lane,py,lane+1,cy+1,color(p));g.fill(lane,py,x+12,py+1,color(p));g.fill(lane,cy,x+12,cy+1,color(p));
                }
            }
        }
    }
    private void line(GuiGraphics g,String value,int x,int y,int color,int max){g.drawString(font,font.plainSubstrByWidth(value,max),x,y,color,false);}
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    private String tech(Technology t){return tr("pokelab.technology."+t.name().toLowerCase(Locale.ROOT));}
    private String speciesName(String id){
        if(id.indexOf('…')>=0)return id;
        String path=id.contains(":")?id.substring(id.indexOf(':')+1):id;
        String key="cobblemon.species."+path+".name";
        return net.minecraft.client.resources.language.I18n.exists(key)?tr(key):id;
    }
    private String outcome(ResearchProfile.Result result){return tr("pokelab.journal.outcome."+result.name().toLowerCase(Locale.ROOT));}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        line(g,title.getString(),10,9,0xffd5f3ec,320);
        line(g,tr("pokelab.journal.level",menu.level()),14,30,0xffa5e3d4,70);
        line(g,"XP: "+menu.xp(),91,30,0xffd0e7e4,110);
        line(g,"PR: "+menu.points(),210,30,0xffedcc78,114);
        if(menu.tab()==0){
            for(int i=0;i<JournalRules.ROWS;i++){
                String name=menu.name(i);if(name.isEmpty())continue;
                int y=82+i*17,state=menu.state(i);
                line(g,speciesName(name),15,y,0xffdceeea,126);
                line(g,state==0?tr("pokelab.journal.legacy"):tr("pokelab.journal.scans",menu.scans(i)),147,y,0xff9ec6c5,85);
                line(g,state==0?"—":tr("pokelab.journal.range",menu.min(i),menu.max(i)),240,y,0xffb3d3dd,84);
            }
            if(menu.count()==0)line(g,tr("pokelab.journal.empty"),15,82,0xffa4c4c6,306);
            line(g,tr("pokelab.journal.total",menu.count()),10,184,0xffa5d6cb,320);
        }else if(menu.tab()==2){
            for(int i=0;i<claims.length;i++){
                Mission mission=Mission.values()[i];int y=78+i*20;
                line(g,tr("pokelab.mission."+mission.name().toLowerCase(Locale.ROOT)),15,y,0xffdceeea,135);
                line(g,menu.scans(i)+"/"+mission.target,155,y,0xffa5e3d4,46);
                line(g,"+"+mission.reward+" PR",198,y,0xffedcc78,48);
            }
            line(g,tr("pokelab.mission.reset"),10,199,0xffa5d6cb,320);
        }else{
            line(g,tr("pokelab.branch."+branch().name().toLowerCase(Locale.ROOT)),10,75,0xffa5e3d4,150);
            Technology t=menu.selected();
            line(g,tech(t),176,78,0xffdceeea,146);
            line(g,tr("pokelab.journal.cost",t.cost),176,92,menu.points()>=t.cost?0xffdceeea:0xffe58e7c,146);
            line(g,tr("pokelab.journal.xp_required",t.minXp),176,104,menu.xp()>=t.minXp?0xffdceeea:0xffe58e7c,146);
            line(g,tr("pokelab.journal.requirements"),176,118,0xffa5d6cb,146);
            if(t.prerequisites.isEmpty())line(g,tr("pokelab.journal.none"),176,130,0xffa5d6cb,146);
            for(int i=0;i<t.prerequisites.size();i++){
                Technology p=t.prerequisites.get(i);
                line(g,(JournalRules.known(menu.mask(),p)?"[+] ":"[-] ")+tech(p),176,130+i*12,JournalRules.known(menu.mask(),p)?0xff6edcb5:0xffe58e7c,146);
            }
            var result=menu.result();
            line(g,result!=null?outcome(result):outcome(menu.eligibility(t)),176,158,color(t),146);
        }
        g.drawCenteredString(font,Component.literal(tr("pokelab.journal.page",menu.page()+1,pageCount())),170,211,0xffc7e9df);
    }
}
