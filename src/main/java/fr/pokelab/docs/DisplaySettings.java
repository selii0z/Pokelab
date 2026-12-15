package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public final class DisplaySettings extends Screen {
 private final BlockPos pos;
 private int doc,mode,category,seconds;
 private Button modeButton,categoryButton,durationButton;
 public DisplaySettings(BlockPos pos,int doc,boolean auto,DisplayConfig config){super(Component.literal("Configuration écran"));this.pos=pos;this.doc=doc;mode=auto?1:0;category=0;seconds=30;if(config!=null){mode=auto?1:(config.mode()==2?2:0);category=config.category();seconds=config.seconds();}normalize();}
 private void normalize(){var list=DisplayConfig.documents(category);if(list.stream().noneMatch(d->d.id()==doc))doc=list.getFirst().id();}
 @Override protected void init(){
 int cx=width/2,y=height-94;
 int w=Math.min(216,width-16),left=cx-w/2;
 modeButton=addRenderableWidget(Button.builder(Component.empty(),b->{mode=(mode+1)%3;sync();}).bounds(left,y,w,19).build());
 categoryButton=addRenderableWidget(Button.builder(Component.empty(),b->{category=(category+1)%(Catalog.CATEGORIES.size()-1);normalize();sync();}).bounds(left,y+22,w,19).build());
 addRenderableWidget(Button.builder(Component.literal("<"),b->{doc=DisplayConfig.next(doc,category,-1);}).bounds(left,y+44,27,19).build());
 durationButton=addRenderableWidget(Button.builder(Component.empty(),b->{int[] d=DisplayConfig.DURATIONS;for(int i=0;i<d.length;i++)if(seconds==d[i]){seconds=d[(i+1)%d.length];break;}sync();}).bounds(left+31,y+44,w-62,19).build());
 addRenderableWidget(Button.builder(Component.literal(">"),b->{doc=DisplayConfig.next(doc,category,1);}).bounds(left+w-27,y+44,27,19).build());
 addRenderableWidget(Button.builder(Component.literal("Annuler"),b->onClose()).bounds(left,height-25,w/2-3,20).build());
 addRenderableWidget(Button.builder(Component.literal("Appliquer"),b->{PacketDistributor.sendToServer(new DisplayPacket(pos,doc,mode,category,seconds));onClose();}).bounds(cx+3,height-25,w/2-3,20).build());sync();
 }
 private void sync(){modeButton.setMessage(Component.literal("Mode : "+new String[]{"Fixe","Diaporama","Manuel"}[mode]));categoryButton.setMessage(Component.literal("Département : "+Catalog.CATEGORIES.get(category)));durationButton.setMessage(Component.literal(mode==1?"Durée : "+seconds+" s":"Document précédent / suivant"));durationButton.active=mode==1;}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
 g.fill(0,0,width,height,0xFF0D1720);g.fill(0,0,width,26,0xFF172B38);g.drawCenteredString(font,"POKÉLAB // CONFIGURATION",width/2,8,0x75DED1);
 Catalog.Doc d=Catalog.DOCS.get(doc-1);
 g.drawCenteredString(font,font.plainSubstrByWidth(d.label(),width-18),width/2,29,0xE3F3F4);
 int w=Math.max(1,Math.min(width-20,(height-143)*3/2)),h=w*2/3;
 g.blit(d.texture(),(width-w)/2,42,w,h,0f,0f,1800,1200,1800,1200);super.render(g,mx,my,dt);
 }
 @Override public boolean isPauseScreen(){return false;}
}
