package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
public final class OrientationScreen extends Screen{
 private final Screen parent;private final BlockPos pos;private int tilt,swivel;
 private AngleSlider vertical,horizontal;
 public OrientationScreen(Screen parent,BlockPos pos,int tilt,int swivel){super(Component.literal("Orientation du mini-écran"));this.parent=parent;this.pos=pos;this.tilt=tilt;this.swivel=swivel;}
 @Override protected void init(){
 int w=Math.min(300,width-24),x=(width-w)/2,y=height/2-39;
 vertical=addRenderableWidget(new AngleSlider(x,y,w,true,tilt));
 horizontal=addRenderableWidget(new AngleSlider(x,y+30,w,false,swivel));
 addRenderableWidget(Button.builder(Component.literal("Réinitialiser à 0°"),b->{tilt=swivel=0;vertical.reset();horizontal.reset();}).bounds(x,y+58,w,20).build());
 addRenderableWidget(Button.builder(Component.literal("Annuler"),b->onClose()).bounds(x,y+84,w/2-2,20).build());
 addRenderableWidget(Button.builder(Component.literal("Appliquer"),b->{PacketDistributor.sendToServer(new OrientationPacket(pos,tilt,swivel));onClose();}).bounds(x+w/2+2,y+84,w-w/2-2,20).build());
 }
 private final class AngleSlider extends AbstractSliderButton{
 private final boolean vertical;
 AngleSlider(int x,int y,int w,boolean vertical,int degrees){super(x,y,w,22,Component.empty(),(degrees+45)/90.0);this.vertical=vertical;updateMessage();}
 @Override protected void updateMessage(){int v=vertical?tilt:swivel;setMessage(Component.literal((vertical?"Inclinaison haut / bas : ":"Orientation gauche / droite : ")+(v>0?"+":"")+v+"°"));}
 @Override protected void applyValue(){int angle=MiniGeometry.angle((int)Math.round(value*90-45));if(vertical)tilt=angle;else swivel=angle;updateMessage();}
 void reset(){value=.5;updateMessage();}
 }
 @Override public void render(GuiGraphics g,int mx,int my,float dt){g.fill(0,0,width,height,0xFF0B1722);g.drawCenteredString(font,TerminalTypography.style("POKÉLAB // SUPPORT ARTICULÉ"),width/2,15,0xFF79E0D1);g.drawCenteredString(font,TerminalTypography.style("Deux axes indépendants · pas de 5°"),width/2,34,0xFFA2BAC9);super.render(g,mx,my,dt);}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public void renderBackground(GuiGraphics g,int x,int y,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}