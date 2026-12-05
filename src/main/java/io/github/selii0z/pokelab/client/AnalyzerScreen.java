package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.embryo.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class AnalyzerScreen extends AbstractContainerScreen<AnalyzerMenu>{
    private Button analyze,previous,next;
    private final EmbryoPreview preview=new EmbryoPreview();
    private static final String[] STATS={"hp","attack","defence","sp_attack","sp_defence","speed"};
    public AnalyzerScreen(AnalyzerMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=352;imageHeight=252;inventoryLabelY=122;}
    @Override protected void init(){
        super.init();analyze=addRenderableWidget(LabUi.button(UiStyle.SECURITY,Component.translatable("pokelab.analyzer.start"),b->send(0)).bounds(leftPos+8,topPos+84,162,16).build());
        LabUi.hint(analyze,"pokelab.ui.hint.analyze");
        previous=addRenderableWidget(LabUi.button(UiStyle.SECURITY,Component.literal("<"),b->send(AnalysisRules.SLOTS+1)).bounds(leftPos+301,topPos+25,18,14).build());
        next=addRenderableWidget(LabUi.button(UiStyle.SECURITY,Component.literal(">"),b->send(AnalysisRules.SLOTS+2)).bounds(leftPos+322,topPos+22,18,14).build());
        LabUi.hint(previous,"pokelab.analyzer.previous_egg");LabUi.hint(next,"pokelab.analyzer.next_egg");
    }
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==0&&!hasShiftDown()&&menu.getCarried().isEmpty()&&hoveredSlot!=null&&hoveredSlot.index<AnalysisRules.SLOTS&&hoveredSlot.hasItem()){
            send(hoveredSlot.index+1);return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(analyze!=null){
            boolean any=false;for(int i=0;i<AnalysisRules.SLOTS;i++)any|=menu.getSlot(i).hasItem();
            analyze.active=any&&menu.status()!=1&&menu.status()!=3&&menu.reportStatus()!=3;
            previous.active=next.active=any&&menu.reportStatus()!=3;
        }
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
        if(menu.reportStatus()==1&&mx>=leftPos+242&&mx<leftPos+342&&my>=topPos+52&&my<topPos+90){
            String value=my<topPos+64?field(1)+" / "+field(4):my<topPos+76?tr("pokelab.analyzer.nature")+": "+localized(field(2),"cobblemon.nature.",""):tr("pokelab.analyzer.ability")+": "+localized(field(3),"cobblemon.ability.","");
            g.renderTooltip(font,Component.literal(value),mx,my);
        }
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.GENETICS.accent,23);
        LabUi.panel(g,x+5,y+24,166,94,UiStyle.GENETICS.accent);
        LabUi.panel(g,x+5,y+120,166,89,0xff526f7c);
        LabUi.panel(g,x+5,y+210,166,36,UiStyle.SECURITY.accent);
        LabUi.panel(g,x+178,y+24,168,222,UiStyle.GENETICS.accent);
        g.fill(x+183,y+40,x+341,y+41,0xff405d6b);
        if(menu.reportStatus()==1){
            AnalysisDisplay.chamber(g,x+184,y+52,54,49,UiStyle.GENETICS.accent);
            LabUi.surface(g,x+242,y+52,99,49,0xff405d6b,0xff18303a,0xff0a1a25);
            LabUi.surface(g,x+182,y+106,160,71,0xff3e5764,0xff152832,0xff0b1c28);
            LabUi.panel(g,x+183,y+181,158,29,0xff79d8bc);
        }else{
            AnalysisDisplay.chamber(g,x+209,y+62,106,82,UiStyle.GENETICS.accent);
            AnalysisDisplay.egg(g,x+262,y+103,0xff536f89);
            if(menu.status()==1&&menu.reportStatus()!=3)AnalysisDisplay.scan(g,x+209,y+62,106,82,menu.progress(),0xff79d8bc);
        }
        for(int i=0;i<AnalysisRules.SLOTS;i++){
            int sx=x+8+i%9*18,sy=y+43+i/9*18;slot(g,sx,sy);
            if(menu.analyzed(i))g.fill(sx,sy+14,sx+16,sy+16,0xff55cba8);
            if(menu.selected()==i){g.fill(sx-1,sy-1,sx+17,sy,0xfff0cc69);g.fill(sx-1,sy+16,sx+17,sy+17,0xfff0cc69);}
        }
        if(menu.status()==1){
            AnalysisDisplay.scan(g,x+7,y+41,163,38,menu.progress(),0xff79d8bc);
        }
        LabUi.bar(g,x+8,y+111,78,5,menu.progress(),AnalysisRules.TICKS,UiStyle.GENETICS.accent);
        LabUi.bar(g,x+90,y+111,78,5,menu.energy(),AnalysisRules.CAPACITY,UiStyle.ENERGY);
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)slot(g,x+8+c*18,y+133+r*18);
        for(int c=0;c<9;c++)slot(g,x+8+c*18,y+191);
        if(menu.reportStatus()==1)for(int i=0;i<6;i++){
            AnalysisDisplay.stat(g,x+240,y+110+i*11,78,menu.iv(i),UiStyle.GENETICS.accent);
        }
    }
    private static void slot(GuiGraphics g,int x,int y){LabUi.socket(g,x,y,0xff385765);}
    private void line(GuiGraphics g,String value,int x,int y,int color,int max){LabTypography.fitLeft(g,font,Component.literal(value),x,y,max,color,1f);}
    private String tr(String key){return Component.translatable(key).getString();}
    private String localized(String raw,String prefix,String suffix){if(raw.isEmpty()||raw.equals("?"))return "?";String id=raw.contains(":")?raw.substring(raw.indexOf(':')+1):raw;String key=prefix+id.toLowerCase(java.util.Locale.ROOT)+suffix;return net.minecraft.client.resources.language.I18n.exists(key)?tr(key):raw;}
    private String field(int n){String value=menu.text(n);return value.isEmpty()?"?":value;}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,8,7,230,UiStyle.TEXT);
        LabUi.fitted(g,font,Component.translatable("pokelab.ui.module_analysis"),295,8,102,UiStyle.GENETICS.accent,.9f);
        LabTypography.draw(g,font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,UiStyle.TEXT,false);
        int occupied=0,scanned=0;
        for(int i=0;i<AnalysisRules.SLOTS;i++){if(menu.getSlot(i).hasItem())occupied++;if(menu.analyzed(i))scanned++;}
        LabUi.section(g,font,8,26,160,Component.translatable("pokelab.analyzer.samples_status",scanned,occupied),3,UiStyle.GENETICS.accent);
        String clock=io.github.selii0z.pokelab.incubation.IncubationMath.clock(menu.remainingScan());
        String cycle=menu.status()==3?tr("pokelab.analyzer.paused"):menu.status()==2?tr("pokelab.analyzer.scan_done"):menu.status()==0?tr("pokelab.analyzer.scan_idle"):clock;
        LabUi.fitted(g,font,Component.literal(cycle),47,102,77,menu.status()==3?UiStyle.ENERGY:UiStyle.TEXT,.83f);
        LabUi.fitted(g,font,Component.literal(LabUi.amount(menu.energy())+" FE"),129,102,77,UiStyle.ENERGY,.83f);
        LabUi.section(g,font,183,25,115,Component.literal(menu.selected()>=0?tr("pokelab.analyzer.report")+" "+(menu.selected()+1)+"/"+AnalysisRules.SLOTS:tr("pokelab.analyzer.report")),3,UiStyle.GENETICS.accent);
        int status=menu.reportStatus();
        if(status!=1){
            String key=status==3?"pokelab.analyzer.locked":status==2?"pokelab.analyzer.unavailable":"pokelab.analyzer.select";
            line(g,tr(key),183,45,UiStyle.TEXT,157);
            if(status==0){
                if(menu.selected()>=0&&menu.selectedTimer()>=0)line(g,tr("pokelab.analyzer.timer")+": "+io.github.selii0z.pokelab.incubation.IncubationMath.clock(menu.selectedTimer()),183,218,UiStyle.TEXT,157);
                LabUi.centered(g,font,Component.translatable(menu.status()==1?"pokelab.ui.scanning":"pokelab.ui.report_empty"),262,154,151,UiStyle.SECURITY.accent);
                LabUi.centered(g,font,Component.translatable("pokelab.ui.report_hint1"),262,171,151,UiStyle.MUTED);
                LabUi.centered(g,font,Component.translatable("pokelab.ui.report_hint2"),262,183,151,UiStyle.MUTED);
            }
            return;
        }
        line(g,localized(field(0),"cobblemon.species.",".name"),184,43,UiStyle.TEXT,151);
        preview.render(g,menu.text(0),menu.text(1),menu.text(10),menu.text(5),191,56);
        line(g,field(1)+" / "+field(4),245,55,0xffb7ced5,94);
        line(g,tr("pokelab.analyzer.nature")+": "+localized(field(2),"cobblemon.nature.",""),245,67,0xffb7ced5,94);
        line(g,tr("pokelab.analyzer.ability")+": "+localized(field(3),"cobblemon.ability.",""),245,79,0xffb7ced5,94);
        line(g,"Shiny: "+(field(5).equals("true")?tr("pokelab.analyzer.yes"):field(5).equals("false")?tr("pokelab.analyzer.no"):"?"),245,91,field(5).equals("true")?UiStyle.ENERGY:UiStyle.MUTED,94);
        int[] ivs=new int[6];
        for(int i=0;i<6;i++){
            int iv=menu.iv(i);ivs[i]=iv;
            line(g,tr("pokelab.analyzer.stat."+STATS[i]),184,109+i*11,UiStyle.TEXT,50);
            line(g,iv<0?"?":Integer.toString(iv),323,109+i*11,iv==31?UiStyle.READY:UiStyle.TEXT,16);
        }
        int total=AnalysisRules.total(ivs);
        line(g,total<0?"IV: ?":String.format(java.util.Locale.ROOT,"IV: %d/186 (%.1f%%)",total,total*100/186.0),190,185,0xff79d8bc,146);
        line(g,tr("pokelab.analyzer.perfect")+": "+(total<0?"?":AnalysisRules.perfect(ivs)+"/6"),190,197,UiStyle.TEXT,146);
        StringBuilder moves=new StringBuilder();for(int i=6;i<10;i++){String move=menu.text(i);if(!move.isEmpty()){if(moves.length()>0)moves.append(" / ");moves.append(localized(move,"cobblemon.move.",""));}}
        LabUi.section(g,font,9,212,158,Component.translatable("pokelab.analyzer.moves"),1,UiStyle.GENETICS.accent);
        line(g,moves.length()==0?"?":moves.toString(),9,232,UiStyle.TEXT,158);
        if(mx>=leftPos+8&&mx<leftPos+172&&my>=topPos+211&&my<topPos+246&&moves.length()>0){g.pose().pushPose();g.pose().translate(-leftPos,-topPos,0);g.renderTooltip(font,Component.literal(moves.toString()),mx,my);g.pose().popPose();}
        line(g,tr("pokelab.analyzer.hidden")+": "+(menu.text(11).equals("hidden")?tr("pokelab.analyzer.yes"):menu.text(11).equals("normal")?tr("pokelab.analyzer.no"):"?"),183,232,menu.text(11).equals("hidden")?0xffe6c46a:0xffd3e6ea,157);
        int selected=menu.selected();
        if(AnalysisRules.validSlot(selected)){
            int timer=menu.selectedTimer();
            if(timer>=0)line(g,tr("pokelab.analyzer.timer")+": "+io.github.selii0z.pokelab.incubation.IncubationMath.clock(timer),183,218,0xffd3e6ea,157);
        }
    }
}
