package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.genetics.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class GeneticScreen extends AbstractContainerScreen<GeneticMenu>{
    private final Button[] party=new Button[6],stats=new Button[6];
    private Button apply,confirm,cancel,history;
    private boolean showingHistory;
    private static final String[] LABELS={"hp","attack","defence","sp_attack","sp_defence","speed"};
    public GeneticScreen(GeneticMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=308;imageHeight=220;}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    private Button add(String label,int x,int y,int w,int id){return addRenderableWidget(LabUi.button(UiStyle.GENETICS,Component.translatable(label),b->send(id)).bounds(leftPos+x,topPos+y,w,18).build());}
    @Override protected void init(){
        super.init();
        for(int i=0;i<6;i++){party[i]=add(Integer.toString(i+1),10+48*i,28,44,i);stats[i]=add("pokelab.genetic."+LABELS[i],10,64+19*i,94,10+i);}
        apply=add("pokelab.genetic.apply",172,176,126,20);confirm=addRenderableWidget(LabUi.button(UiStyle.GENETICS,Component.translatable("pokelab.genetic.confirm"),b->send(menu.token())).bounds(leftPos+172,topPos+176,126,18).build());cancel=add("pokelab.genetic.cancel",10,176,94,22);
        history=addRenderableWidget(LabUi.button(UiStyle.GENETICS,Component.translatable("pokelab.genetic.history"),b->showingHistory=!showingHistory).bounds(leftPos+218,topPos+5,80,18).build());
        for(Button b:party)LabUi.hint(b,"pokelab.ui.hint.party");for(Button b:stats)LabUi.hint(b,"pokelab.ui.hint.stat");LabUi.hint(apply,"pokelab.ui.hint.apply");LabUi.hint(confirm,"pokelab.ui.hint.confirm");LabUi.hint(cancel,"pokelab.ui.hint.cancel");LabUi.hint(history,"pokelab.ui.hint.history");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(apply!=null){
            boolean locked=menu.confirming();if(locked)showingHistory=false;
            history.active=!locked;history.setMessage(Component.translatable(showingHistory?"pokelab.genetic.back":"pokelab.genetic.history"));
            for(int i=0;i<6;i++){party[i].active=!locked&&menu.occupied(i)&&menu.slot()!=i;stats[i].visible=!showingHistory;stats[i].active=!showingHistory&&!locked&&menu.iv(i)>=0&&menu.stat()!=i;}
            apply.visible=!locked&&!showingHistory;apply.active=menu.ready();confirm.visible=locked;confirm.active=locked&&menu.ready();cancel.visible=locked;
        }
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,UiStyle.GENETICS.accent);
        LabUi.panel(g,x+7,y+47,294,15,0xff526f7c);
        LabUi.panel(g,x+7,y+198,294,17,UiStyle.GENETICS.accent);
        AnalysisDisplay.budget(g,x+264,y+51,menu.used(),UiStyle.ENERGY);
        if(showingHistory){for(int i=0;i<3;i++)LabUi.panel(g,x+10,y+66+i*34,288,30,UiStyle.GENETICS.accent);return;}
        for(int i=0;i<6;i++){
            int sy=y+69+i*19;
            g.fill(x+108,sy-4,x+300,sy+11,menu.stat()==i?0xff304550:0xff142631);
            AnalysisDisplay.stat(g,x+111,sy,151,menu.iv(i),menu.stat()==i?UiStyle.ENERGY:UiStyle.GENETICS.accent);
            if(menu.stat()==i&&menu.iv(i)>=0&&menu.iv(i)<31){
                int px=x+111+151*(menu.iv(i)+1)/31;
                g.fill(px-1,sy-2,px,sy+8,UiStyle.ENERGY);
            }
        }
    }
    private void line(GuiGraphics g,String value,int x,int y,int color,int max){g.drawString(font,font.plainSubstrByWidth(value,max),x,y,color,false);}
    private String tr(String key,Object... values){return Component.translatable(key,values).getString();}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,10,9,200,0xffd6eeea);
        String species=menu.species(),path=species.contains(":")?species.substring(species.indexOf(':')+1):species,key="cobblemon.species."+path+".name";
        line(g,species.isEmpty()?tr("pokelab.genetic.choose"):net.minecraft.client.resources.language.I18n.exists(key)?tr(key):species,10,50,0xffd6eeea,155);
        line(g,tr("pokelab.genetic.used",menu.used()),172,50,0xffe6c46a,88);
        if(showingHistory){
            for(int i=0;i<3;i++){
                int stat=menu.historyStat(i),before=menu.historyBefore(i),status=menu.historyStatus(i),y=72+i*34;
                String detail=i>=menu.used()?tr("pokelab.genetic.unused"):stat<0||stat>=6||before<0?tr("pokelab.genetic.legacy"):tr("pokelab.genetic."+LABELS[stat])+" : "+before+" → "+(before+1);
                line(g,"#"+(i+1)+"  "+detail,16,y,0xffd6eeea,280);
                if(i<menu.used()&&status!=0)line(g,tr(status==EditRecord.APPLIED?"pokelab.genetic.applied":"pokelab.genetic.uncertain"),16,y+12,status==EditRecord.APPLIED?0xff60c2a9:0xffe6c46a,280);
            }
            line(g,tr("pokelab.genetic.audit_note"),10,202,0xffa5d6cb,288);return;
        }
        for(int i=0;i<6;i++)line(g,menu.iv(i)<0?"—":menu.iv(i)+"/31",269,68+i*19,0xffe5f1ed,29);
        String status=menu.confirming()?tr("pokelab.genetic.warning"):menu.result()!=0?tr("pokelab.genetic.result."+menu.result()):menu.ready()?tr("pokelab.genetic.cost"):tr("pokelab.genetic.requirements");
        line(g,status,10,202,menu.confirming()?UiStyle.ENERGY:UiStyle.TEXT,288);
    }
}
