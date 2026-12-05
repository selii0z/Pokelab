package io.github.selii0z.pokelab.client;
import io.github.selii0z.pokelab.energy.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class GeneratorScreen extends AbstractContainerScreen<GeneratorMenu>{
    private static final String P="pokelab.generator.ui.";
    private static final int ACCENT=UiStyle.ENGINEERING.accent;
    private Button toggle;
    public GeneratorScreen(GeneratorMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=340;imageHeight=252;}
    @Override protected void init(){
        super.init();toggle=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable(P+"pause"),b->{
            if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
        }).bounds(leftPos+204,topPos+224,124,20).build());
        LabUi.hint(toggle,P+"toggle_hint");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(toggle!=null)toggle.setMessage(Component.translatable(P+(menu.enabled()?"pause":"resume")));
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,ACCENT,23);
        LabUi.panel(g,x+5,y+24,190,115,ACCENT);
        LabUi.panel(g,x+5,y+142,190,105,0xff526f7c);
        LabUi.panel(g,x+199,y+24,136,223,ACCENT);
        for(int i=0;i<GeneratorRules.SLOTS;i++){
            int sx=x+16+i*26,sy=y+48;
            LabUi.surface(g,sx-4,sy-4,24,24,0xff53636a,0xff303c42,0xff151e27);
        }
        for(var slot:menu.slots)LabUi.socket(g,x+slot.x,y+slot.y,0xff526f7c);
        LabUi.bar(g,x+12,y+125,176,7,menu.energy(),GeneratorRules.CAPACITY,UiStyle.ENERGY);
        LabUi.bar(g,x+207,y+91,120,6,menu.burn(),menu.burnTotal(),ACCENT);
        LabUi.bar(g,x+207,y+206,120,6,menu.lava(),GeneratorRules.TANK,0xffed9749);
    }
    private Component tr(String key,Object... args){return Component.translatable(P+key,args);}
    private static String time(int ticks){int s=GeneratorRules.seconds(ticks);return String.format(java.util.Locale.ROOT,"%02d:%02d:%02d",s/3600,s/60%60,s%60);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,8,7,218,UiStyle.TEXT);
        LabUi.fitted(g,font,Component.translatable("pokelab.ui.module_power"),280,8,106,ACCENT,.9f);
        LabUi.section(g,font,9,26,182,tr("fuel"),7,ACCENT);
        LabUi.fitted(g,font,tr("return"),160,70,62,UiStyle.MUTED,.85f);
        LabUi.text(g,font,tr("fuel_types"),12,81,176,UiStyle.MUTED);
        LabUi.metric(g,font,12,93,176,29,Component.translatable("pokelab.ui.energy_reserve"),LabUi.energy(menu.energy(),GeneratorRules.CAPACITY),UiStyle.ENERGY);
        LabUi.section(g,font,9,145,182,playerInventoryTitle,7,0xff8199aa);
        String status=!menu.enabled()?"paused":!GeneratorRules.room(menu.energy())?"full":menu.remaining()==0?"empty":"running";
        LabUi.section(g,font,203,26,128,Component.translatable("pokelab.ui.thermal_status"),7,ACCENT);
        LabUi.indicator(g,font,207,44,120,tr(status),status.equals("running")?UiStyle.READY:UiStyle.ENERGY);
        LabUi.metric(g,font,207,60,120,29,tr("current"),Component.literal(time(menu.burn())),UiStyle.TEXT);
        LabUi.metric(g,font,207,101,120,31,tr("remaining"),Component.literal(time(menu.remaining())),ACCENT);
        LabUi.fitted(g,font,tr("estimate"),267,135,120,UiStyle.MUTED,.8f);
        LabUi.text(g,font,tr("rate",GeneratorRules.RATE),207,151,120,ACCENT);
        LabUi.text(g,font,tr("output",GeneratorRules.OUTPUT),207,165,120,UiStyle.TEXT);
        LabUi.section(g,font,203,179,128,Component.translatable("pokelab.ui.lava_tank"),7,0xffed9749);
        LabUi.text(g,font,tr("lava",menu.lava()),207,196,120,UiStyle.MUTED);
    }
}
