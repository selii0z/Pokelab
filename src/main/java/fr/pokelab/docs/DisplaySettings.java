package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public final class DisplaySettings extends Screen {
 private final BlockPos pos;
 private int doc;
 private boolean auto;
 private Button mode;
 public DisplaySettings(BlockPos pos,int doc,boolean auto){super(Component.literal("Configuration écran"));this.pos=pos;this.doc=doc;this.auto=auto;}
 @Override protected void init(){
 int cx=width/2,y=height-50;
 addRenderableWidget(Button.builder(Component.literal("<"),b->{doc=(doc+27)%29+1;}).bounds(cx-108,y,26,20).build());
 addRenderableWidget(Button.builder(Component.literal(">"),b->{doc=doc%29+1;}).bounds(cx+82,y,26,20).build());
 mode=addRenderableWidget(Button.builder(Component.empty(),b->{auto=!auto;sync();}).bounds(cx-78,y,156,20).build());
 addRenderableWidget(Button.builder(Component.literal("Annuler"),b->onClose()).bounds(cx-108,height-25,100,20).build());
 addRenderableWidget(Button.builder(Component.literal("Appliquer"),b->{PacketDistributor.sendToServer(new DisplayPacket(pos,doc,auto));onClose();}).bounds(cx+8,height-25,100,20).build());sync();
 }
 private void sync(){mode.setMessage(Component.literal(auto?"Diaporama (30 s)":"Document fixe"));}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
 g.fill(0,0,width,height,0xFF0D1720);g.drawCenteredString(font,"POKÉLAB // CONFIGURATION",width/2,8,0x75DED1);
 Catalog.Doc d=Catalog.DOCS.get(doc-1);
 g.drawCenteredString(font,font.plainSubstrByWidth(d.label(),width-18),width/2,22,0xE3F3F4);
 int w=Math.max(1,Math.min(width-20,(height-90)*3/2)),h=w*2/3;
 g.blit(d.texture(),(width-w)/2,36,w,h,0f,0f,1800,1200,1800,1200);super.render(g,mx,my,dt);
 }
 @Override public boolean isPauseScreen(){return false;}
}
