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
    public GeneratorScreen(GeneratorMenu menu,Inventory inventory,Component title){super(menu,inventory,title);imageWidth=316;imageHeight=216;}
    @Override protected void init(){
        super.init();toggle=addRenderableWidget(LabUi.button(UiStyle.ENGINEERING,Component.translatable(P+"pause"),b->{
            if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
        }).bounds(leftPos+194,topPos+185,108,22).build());
        LabUi.hint(toggle,P+"toggle_hint");
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        if(toggle!=null)toggle.setMessage(Component.translatable(P+(menu.enabled()?"pause":"resume")));
        super.render(g,mx,my,dt);renderTooltip(g,mx,my);
    }
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        int x=leftPos,y=topPos;
        LabUi.housing(g,x,y,imageWidth,imageHeight,ACCENT);
        LabUi.panel(g,x+8,y+30,178,80,ACCENT);
        LabUi.panel(g,x+8,y+116,178,94,0xff526f7c);
        LabUi.panel(g,x+190,y+30,118,180,ACCENT);
        for(int i=0;i<GeneratorRules.SLOTS;i++)LabUi.socket(g,x+16+i*18,y+48,ACCENT);
        LabUi.socket(g,x+144,y+48,0xff526f7c);
        for(int i=0;i<36;i++)LabUi.socket(g,x+16+i%9*18,y+(i<27?135+i/9*18:193),0xff526f7c);
        LabUi.bar(g,x+16,y+94,162,7,menu.energy(),GeneratorRules.CAPACITY,UiStyle.ENERGY);
        LabUi.bar(g,x+198,y+80,102,5,menu.burn(),menu.burnTotal(),ACCENT);
    }
    private void label(GuiGraphics g,String key,int x,int y,int max,int color,Object... args){LabUi.text(g,font,Component.translatable(P+key,args),x,y,max,color);}
    private static String time(int ticks){int s=GeneratorRules.seconds(ticks);return String.format(java.util.Locale.ROOT,"%02d:%02d:%02d",s/3600,s/60%60,s%60);}
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        LabUi.heading(g,font,title,12,10,290,UiStyle.TEXT);
        label(g,"fuel",16,36,162,UiStyle.TEXT);
        label(g,"fuel_types",16,70,162,UiStyle.MUTED);
        LabUi.readout(g,font,LabUi.energy(menu.energy(),GeneratorRules.CAPACITY),16,83,162,ACCENT);
        LabUi.text(g,font,playerInventoryTitle,16,121,162,UiStyle.TEXT);
        String status=!menu.enabled()?"paused":!GeneratorRules.room(menu.energy())?"full":menu.remaining()==0?"empty":"running";
        label(g,status,198,38,102,ACCENT);
        label(g,"current",198,57,102,UiStyle.MUTED);
        LabUi.readout(g,font,Component.literal(time(menu.burn())),198,69,102,UiStyle.TEXT);
        label(g,"remaining",198,94,102,UiStyle.MUTED);
        LabUi.readout(g,font,Component.literal(time(menu.remaining())),198,106,102,UiStyle.TEXT);
        label(g,"estimate",198,118,102,UiStyle.MUTED);
        label(g,"rate",198,139,102,ACCENT,GeneratorRules.RATE);
        label(g,"output",198,152,102,UiStyle.TEXT,GeneratorRules.OUTPUT);
        label(g,"lava",198,167,102,UiStyle.MUTED,menu.lava());
    }
}
