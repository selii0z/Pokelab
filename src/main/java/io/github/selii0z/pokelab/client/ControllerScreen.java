package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.energy.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class ControllerScreen extends AbstractContainerScreen<ControllerMenu>{
    private Button prev,next,filter,history,back,hold,shared,pipes,groups,scope,stopAll,resumeAll,confirm,cancel,assignment,profileToggle,profileChoice,profileApply,members;
    private final Button[] profileBits=new Button[5];
    private final Button[] manage=new Button[MonitorMath.ROWS];
    public ControllerScreen(ControllerMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=340;imageHeight=252;}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override protected void init(){
        super.init();prev=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.journal.previous"),b->send(0)).bounds(leftPos+10,topPos+226,70,20).build());
        next=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.journal.next"),b->send(1)).bounds(leftPos+260,topPos+226,70,20).build());
        filter=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.controller.filter.0"),b->send(2)).bounds(leftPos+172,topPos+5,76,18).build());
        history=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.controller.history"),b->send(3)).bounds(leftPos+252,topPos+5,78,18).build());
        for(int i=0;i<manage.length;i++){final int row=i;manage[i]=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.control.manage"),b->send(menu.rowToken(row))).bounds(leftPos+252,topPos+91+i*20,78,18).build());}
        back=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.control.back"),b->send(4)).bounds(leftPos+10,topPos+226,100,20).build());
        hold=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(menu.held()?6:5)).bounds(leftPos+15,topPos+132,310,20).build());
        shared=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(menu.shared()?7:8)).bounds(leftPos+15,topPos+158,150,20).build());
        pipes=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(menu.pipes()?9:10)).bounds(leftPos+175,topPos+158,150,20).build());
        groups=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.control.groups"),b->send(11)).bounds(leftPos+90,topPos+226,160,20).build());
        scope=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(12)).bounds(leftPos+15,topPos+96,310,20).build());
        stopAll=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.control.bulk_stop"),b->send(13)).bounds(leftPos+15,topPos+152,150,20).build());
        resumeAll=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.control.bulk_resume"),b->send(14)).bounds(leftPos+175,topPos+152,150,20).build());
        confirm=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(menu.bulkTicket())).bounds(leftPos+15,topPos+184,150,20).build());
        cancel=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.control.cancel"),b->send(15)).bounds(leftPos+175,topPos+184,150,20).build());
        assignment=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(16)).bounds(leftPos+120,topPos+226,210,20).build());
        profileToggle=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(17)).bounds(leftPos+252,topPos+5,78,18).build());
        members=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.members.title"),b->send(17)).bounds(leftPos+200,topPos+5,130,18).build());
        profileChoice=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(18)).bounds(leftPos+15,topPos+96,310,20).build());
        for(int i=0;i<5;i++){final int group=i;profileBits[i]=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.empty(),b->send(12+group)).bounds(leftPos+15+i*62,topPos+122,60,20).build());}
        profileApply=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable("pokelab.profiles.apply"),b->send(19)).bounds(leftPos+15,topPos+184,310,20).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){if(prev!=null){boolean chart=menu.historyView(),detail=menu.detailView(),bulk=menu.bulkView(),pending=menu.bulkAction()!=0,profile=bulk&&menu.profileView();prev.visible=next.visible=filter.visible=!chart&&!detail&&!bulk;history.visible=!detail&&!bulk;
        for(int i=0;i<manage.length;i++){manage[i].visible=!chart&&!detail&&!bulk&&menu.rowToken(i)!=0;manage[i].active=manage[i].visible;}
        hold.visible=shared.visible=pipes.visible=detail;back.visible=back.active=detail||bulk;
        groups.visible=groups.active=!chart&&!detail&&!bulk;assignment.visible=detail;assignment.active=detail&&menu.canOperate();assignment.setMessage(Component.literal(LabTypography.truncate(font,tr("pokelab.control.assignment",groupTitle(menu.machineGroup(),false)),198)));
        members.visible=detail;members.active=detail&&menu.canManage();profileToggle.visible=bulk;profileToggle.active=bulk&&!pending;profileToggle.setMessage(Component.translatable(profile?"pokelab.profiles.groups":"pokelab.profiles.tab"));
        profileChoice.visible=profile;profileChoice.active=profile&&!pending;profileChoice.setMessage(Component.translatable("pokelab.profiles.name."+menu.profileIndex()));
        for(int i=0;i<5;i++){profileBits[i].visible=profile;profileBits[i].active=profile&&!pending&&ProductionProfiles.custom(menu.profileIndex());profileBits[i].setMessage(Component.translatable(ProductionProfiles.held(menu.profileMaskValue(),i)?"pokelab.profiles.bit_stop":"pokelab.profiles.bit_run",i));}
        profileApply.visible=profile&&!pending;profileApply.active=profile&&!pending&&!menu.bulkExhausted()&&menu.profileStops()+menu.profileResumes()>0;
        scope.visible=bulk&&!profile;scope.active=bulk&&!profile&&!pending;scope.setMessage(Component.literal(LabTypography.truncate(font,groupTitle(menu.groupScope(),true),298)));
        stopAll.visible=resumeAll.visible=bulk&&!profile&&!pending;stopAll.active=bulk&&!pending&&!menu.bulkExhausted()&&menu.groupCount()>menu.groupHeld();resumeAll.active=bulk&&!pending&&!menu.bulkExhausted()&&menu.groupHeld()>0;
        confirm.visible=cancel.visible=bulk&&pending;confirm.active=cancel.active=bulk&&pending;confirm.setMessage(Component.translatable("pokelab.control.confirm",menu.bulkCount()));hold.active=detail&&menu.canOperate();shared.active=pipes.active=detail&&menu.canManage();
        hold.setMessage(Component.translatable(menu.held()?"pokelab.control.resume":"pokelab.control.hold"));shared.setMessage(Component.translatable(menu.shared()?"pokelab.control.make_private":"pokelab.control.make_public"));pipes.setMessage(Component.translatable(menu.pipes()?"pokelab.control.pipes_off":"pokelab.control.pipes_on"));prev.active=menu.page()>0;next.active=menu.page()+1<MonitorMath.pages(menu.visibleCount());filter.setMessage(Component.translatable("pokelab.controller.filter."+menu.filter()));history.setMessage(Component.translatable(chart?"pokelab.controller.machines":"pokelab.controller.history"));}super.render(g,mx,my,dt);renderTooltip(g,mx,my);}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.ENGINEERING.accent,23);
        LabUi.panel(g,x+10,y+23,320,42,UiStyle.ENGINEERING.accent);
        LabUi.bar(g,x+15,y+39,310,6,MonitorMath.percent(menu.stored(),menu.capacity()),100,UiStyle.ENERGY);
        LabUi.surface(g,x+12,y+47,156,15,0xff3d655d,0xff183c36,UiStyle.BODY);
        LabUi.surface(g,x+171,y+47,157,15,0xff76623e,0xff3c3528,UiStyle.BODY);
        if(menu.detailView()||menu.bulkView()){LabUi.panel(g,x+10,y+91,320,118,UiStyle.ENGINEERING.accent);return;}
        if(menu.historyView()){
            int scale=scale();LabUi.panel(g,x+10,y+91,320,118,UiStyle.ENGINEERING.accent);
            for(int j=0;j<=4;j++){int gy=y+103+j*24;g.fill(x+16,gy,x+325,gy+1,0xff405361);}
            for(int i=0;i<MonitorHistory.LIMIT;i++){
                int p=menu.historyProduction(i),c=menu.historyConsumption(i);if(p<0||c<0)continue;
                int bx=x+17+i*10,base=y+199;
                int ph=MonitorHistory.height(p,scale,96),ch=MonitorHistory.height(c,scale,96);
                if(ph>0)g.fill(bx,base-ph,bx+4,base,0xff78d8ba);
                if(ch>0)g.fill(bx+4,base-ch,bx+8,base,0xffe6c46a);
            }
            return;
        }
        for(int i=0;i<MonitorMath.ROWS;i++){int sy=y+91+i*20;LabUi.surface(g,x+10,sy,320,19,0xff3d535e,i%2==0?0xff213844:0xff1a303c,UiStyle.BODY);
            LabUi.bar(g,x+155,sy+12,88,4,MonitorMath.percent(menu.stored(i),menu.capacity(i)),100,MonitorMath.low(menu.stored(i),menu.capacity(i))?UiStyle.ENERGY:UiStyle.READY);}
    }
    private String groupTitle(int group,boolean all){
        String base=tr(group==0&&all?"pokelab.control.all_groups":"pokelab.control.group."+group);
        return group==0||menu.groupLabel().isEmpty()?base:base+" : "+menu.groupLabel();
    }
    private String machineTitle(int row){String label=menu.machineLabel(row);return label.isEmpty()?tr("block.pokelab."+menu.name(row)):label;}
    private int scale(){int max=10;for(int i=0;i<MonitorHistory.LIMIT;i++)max=Math.max(max,Math.max(menu.historyProduction(i),menu.historyConsumption(i)));return max;}
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    private String rate(int n){return n<0?"—":String.format(java.util.Locale.ROOT,"%.1f FE/t",n/10.0);}
    private void line(GuiGraphics g,String value,int x,int y,int color,int max){LabTypography.fitLeft(g,font,Component.literal(value),x,y,max,color,1f);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,10,9,158,0xffd6eeea);
        line(g,tr("pokelab.controller.reserve",menu.stored(),menu.capacity()),15,28,0xffdceeea,310);
        line(g,tr("pokelab.controller.production",rate(menu.production())),15,50,0xff78d8ba,150);line(g,tr("pokelab.controller.consumption",rate(menu.consumption())),175,50,0xffe6c46a,150);
        line(g,tr("pokelab.controller.network",menu.count(),menu.cables()),10,70,0xffa5d6cb,320);
        line(g,tr("pokelab.controller.alerts",menu.active(),menu.paused(),menu.low()),10,80,0xffe6c46a,320);
        if(menu.bulkView()&&menu.profileView()){
            line(g,tr("pokelab.profiles.legend"),15,147,0xffa5d6cb,310);
            line(g,tr("pokelab.profiles.changes",menu.profileStops(),menu.profileResumes()),15,159,0xffdceeea,310);
            line(g,tr(menu.bulkAction()!=0?"pokelab.profiles.pending":menu.bulkExhausted()?"pokelab.control.reopen":"pokelab.control.bulk_note"),15,171,0xffe6c46a,310);
            line(g,tr("pokelab.control.scope"),10,214,0xffa5d6cb,320);return;
        }
        if(menu.bulkView()){
            line(g,tr("pokelab.control.eligible",menu.groupCount(),menu.groupHeld()),15,122,0xffdceeea,310);
            line(g,tr("pokelab.control.bulk_note"),15,134,0xffa5d6cb,310);
            if(menu.bulkAction()!=0)line(g,tr(menu.bulkAction()==1?"pokelab.control.pending_stop":"pokelab.control.pending_resume",menu.bulkCount()),15,159,0xffe6c46a,310);
            else if(menu.bulkExhausted())line(g,tr("pokelab.control.reopen"),15,184,0xffe6c46a,310);
            line(g,tr("pokelab.control.scope"),10,214,0xffa5d6cb,320);return;
        }
        if(menu.detailView()){
            line(g,machineTitle(0),15,96,0xffdceeea,310);
            line(g,menu.stored(0)+" / "+menu.capacity(0)+" FE | "+tr("pokelab.controller.status."+menu.status(0)),15,108,0xffa5d6cb,310);
            line(g,tr(menu.held()?"pokelab.control.held":"pokelab.control.enabled")+(menu.collectiveHeld()?" | "+tr("pokelab.control.collective_held"):""),15,120,menu.held()||menu.collectiveHeld()?0xffe6c46a:0xff79d8bc,310);
            line(g,tr(menu.shared()?"pokelab.control.public":"pokelab.control.private")+" | "+tr(menu.pipes()?"pokelab.control.pipes_enabled":"pokelab.control.pipes_disabled"),15,184,0xffdceeea,310);
            line(g,menu.machineLabel(0).isEmpty()?tr("pokelab.control.finish_cycle"):tr("block.pokelab."+menu.name(0)),15,196,0xffa5d6cb,310);
            line(g,tr("pokelab.control.scope"),10,214,0xffa5d6cb,320);return;
        }
        if(menu.historyView()){
            int samples=0;for(int i=0;i<MonitorHistory.LIMIT;i++)if(menu.historyProduction(i)>=0)samples++;
            line(g,tr("pokelab.controller.scale",rate(scale())),16,93,0xffb3cbd2,307);
            if(samples==0)line(g,tr("pokelab.controller.waiting"),19,139,0xffdceeea,300);
            line(g,tr("pokelab.controller.samples",samples),10,214,0xffa5d6cb,320);
            String balance=menu.production()<0||menu.consumption()<0?"—":String.format(java.util.Locale.ROOT,"%+.1f FE/t",MonitorHistory.balance(menu.production(),menu.consumption())/10.0);
            line(g,tr("pokelab.controller.balance",balance),10,226,0xffdceeea,320);
            line(g,tr(menu.flags()!=0?"pokelab.controller.partial":"pokelab.controller.note"),10,238,0xffa5d6cb,320);return;
        }
        for(int i=0;i<MonitorMath.ROWS;i++){
            String name=menu.name(i);if(name.isEmpty())continue;int y=94+i*20;
            line(g,machineTitle(i),15,y,0xffdceeea,138);
            line(g,menu.dx(i)+","+menu.dy(i)+","+menu.dz(i),15,y+9,0xff9ec6c5,138);
            line(g,menu.stored(i)+"/"+menu.capacity(i),155,y,0xffdceeea,88);
            int status=menu.status(i);line(g,tr("pokelab.controller.status."+status),menu.rowToken(i)!=0?94:250,menu.rowToken(i)!=0?y+9:y, status==1?0xff78d8ba:status==2?0xffe6c46a:0xff9ec6c5,menu.rowToken(i)!=0?58:77);
        }
        if(menu.visibleCount()==0)line(g,tr(menu.count()==0?"pokelab.controller.empty":"pokelab.controller.no_alerts"),15,94,0xffa5d6cb,310);
        line(g,tr(menu.flags()!=0?"pokelab.controller.partial":"pokelab.controller.note"),10,214,0xffa5d6cb,225);
        line(g,tr("pokelab.journal.page",menu.page()+1,MonitorMath.pages(menu.visibleCount())),240,214,0xffc7e9df,90);
    }
}
