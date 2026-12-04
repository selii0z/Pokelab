package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.security.CollaboratorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class CollaboratorScreen extends AbstractContainerScreen<CollaboratorMenu> {
    private Button trusted,online,prev,next,audit,filter;
    private final Button[] action=new Button[CollaboratorMenu.ROWS];
    public CollaboratorScreen(CollaboratorMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=340;imageHeight=252;}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    private Button button(String key,int x,int y,int w,int id){return addRenderableWidget(LabUi.button(UiStyle.SECURITY,Component.translatable(key),b->send(id)).bounds(leftPos+x,topPos+y,w,18).build());}
    @Override protected void init(){
        super.init();trusted=button("pokelab.members.trusted",10,62,105,0);online=button("pokelab.members.online",118,62,105,1);audit=button("pokelab.audit.tab",226,62,104,5);filter=button("pokelab.audit.filter.0",212,5,118,6);
        for(int i=0;i<action.length;i++){final int row=i;action[i]=addRenderableWidget(LabUi.button(UiStyle.SECURITY,Component.empty(),b->send(menu.token(row))).bounds(leftPos+250,topPos+87+i*21,80,18).build());}
        prev=button("pokelab.journal.previous",10,226,76,2);next=button("pokelab.journal.next",254,226,76,3);button("pokelab.control.back",104,226,132,4);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(trusted!=null){trusted.active=menu.tab()!=0;online.active=menu.tab()!=1;audit.active=menu.tab()!=2;filter.visible=filter.active=menu.tab()==2;filter.setMessage(Component.translatable("pokelab.audit.filter."+menu.auditFilter()));prev.active=menu.page()>0;next.active=(menu.page()+1)*CollaboratorMenu.ROWS<menu.count();
            for(int i=0;i<action.length;i++){action[i].visible=menu.tab()!=2&&!menu.name(i).isEmpty();action[i].active=action[i].visible&&menu.token(i)!=0;action[i].setMessage(Component.translatable(menu.tab()==0?"pokelab.members.revoke":"pokelab.members.grant"));}}
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;g.fill(x,y,x+340,y+252,0xff293a43);LabUi.frame(g,x,y,imageWidth,imageHeight,UiStyle.SECURITY.accent);g.fill(x+2,y+2,x+338,y+250,0xff11262d);
        g.fill(x+10,y+23,x+330,y+56,0xff203740);
        for(int i=0;i<action.length;i++){int sy=y+86+i*21;g.fill(x+10,sy,x+330,sy+20,i%2==0?0xff203740:0xff19333b);
            if(!menu.name(i).isEmpty())g.fill(x+15,sy+7,x+21,sy+13,menu.tab()==2?0xff8fa9dc:menu.online(i)?0xff79d8bc:0xff899aa2);}
    }
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    private void line(GuiGraphics g,String value,int x,int y,int color,int max){g.drawString(font,font.plainSubstrByWidth(value,max),x,y,color,false);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,10,9,320,0xffd6eeea);
        line(g,menu.machine().isEmpty()?tr("block.pokelab."+menu.type()):menu.machine(),15,27,0xffdceeea,310);
        line(g,tr("pokelab.members.owner",menu.owner()),15,38,0xffa5d6cb,310);
        line(g,tr("pokelab.members.count",menu.trusted())+" | "+tr(menu.shared()?"pokelab.control.public":"pokelab.control.private")+" | "+tr(menu.pipes()?"pokelab.control.pipes_enabled":"pokelab.control.pipes_disabled"),15,49,0xffa5d6cb,310);
        if(menu.tab()==2){
            for(int i=0;i<action.length;i++)if(menu.auditKind(i)>=0){
                int y=90+i*21;
                line(g,tr("pokelab.audit.kind."+menu.auditKind(i))+" : "+menu.auditDetail(i),26,y,0xffdceeea,210);
                line(g,menu.name(i),26,y+9,0xffa5d6cb,192);
                line(g,"t "+menu.auditTick(i),220,y+9,0xff9ec6c5,106);
            }
            if(menu.count()==0)line(g,tr("pokelab.audit.empty"),26,94,0xffa5d6cb,300);
            line(g,tr("pokelab.audit.note"),10,215,0xffa5d6cb,320);return;
        }
        for(int i=0;i<action.length;i++)if(!menu.name(i).isEmpty()){
            int y=90+i*21;line(g,menu.name(i),26,y,0xffdceeea,218);line(g,tr(menu.online(i)?"pokelab.members.connected":"pokelab.members.offline"),26,y+9,menu.online(i)?0xff79d8bc:0xffa5b4be,218);
        }
        if(menu.count()==0)line(g,tr("pokelab.members.empty"),26,94,0xffa5d6cb,218);
        String msg=menu.result()!=0?tr("pokelab.members.result."+menu.result()):menu.exhausted()?tr("pokelab.members.reopen"):tr("pokelab.members.note");
        line(g,msg,10,215,0xffa5d6cb,320);
    }
}
