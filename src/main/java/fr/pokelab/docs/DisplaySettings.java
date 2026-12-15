package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

public final class DisplaySettings extends Screen {
 private final BlockPos pos;
 private final boolean rear;
 private boolean fill;
 private Button fitButton;
 private int doc,mode,category,seconds,brightness,mask=DisplayConfig.ALL_MASK;
 private Button modeButton,categoryButton,durationButton,brightnessButton,prev,next,playlistButton;
 private static final String[] MODES={"Fixe","Diaporama","Manuel","Veille"};
 public DisplaySettings(BlockPos pos,int doc,boolean auto,int brightness,DisplayConfig config,boolean rear){super(Component.literal("Configuration écran"));this.pos=pos;this.rear=rear;this.doc=doc==30?(config==null?1:config.selected()):doc;this.brightness=brightness;mode=doc==30?3:auto?1:0;category=0;seconds=30;if(config!=null){if(mode!=3)mode=auto?1:(config.mode()==2?2:0);category=config.category();seconds=config.seconds();mask=config.mask();fill=config.frontFill();if(rear){var r=config.rear();this.doc=r.doc();mode=r.mode();category=r.category();seconds=r.seconds();this.brightness=r.brightness();mask=r.mask();fill=r.fill();}}normalize();}
 private void normalize(){var list=DisplayConfig.documents(category,mask);if(list.stream().noneMatch(d->d.id()==doc))doc=list.getFirst().id();}
 @Override protected void init(){
 int cx=width/2,y=height-157;
 int w=Math.min(250,width-16),left=cx-w/2;
 modeButton=addRenderableWidget(Button.builder(Component.empty(),b->{mode=(mode+1)%4;sync();}).bounds(left,y,w,19).build());
 categoryButton=addRenderableWidget(Button.builder(Component.empty(),b->{category=(category+1)%(DisplayConfig.CUSTOM+1);normalize();sync();}).bounds(left,y+21,w,19).build());
 prev=addRenderableWidget(Button.builder(Component.literal("<"),b->{doc=DisplayConfig.next(doc,category,mask,-1);}).bounds(left,y+42,27,19).build());
 durationButton=addRenderableWidget(Button.builder(Component.empty(),b->{int[] d=DisplayConfig.DURATIONS;for(int i=0;i<d.length;i++)if(seconds==d[i]){seconds=d[(i+1)%d.length];break;}sync();}).bounds(left+31,y+42,w-62,19).build());
 next=addRenderableWidget(Button.builder(Component.literal(">"),b->{doc=DisplayConfig.next(doc,category,mask,1);}).bounds(left+w-27,y+42,27,19).build());
 brightnessButton=addRenderableWidget(Button.builder(Component.empty(),b->{brightness=(brightness+1)%3;sync();}).bounds(left,y+63,w,19).build());
 playlistButton=addRenderableWidget(Button.builder(Component.empty(),b->minecraft.setScreen(new PlaylistScreen(this,mask))).bounds(left,y+84,w,19).build());
 fitButton=addRenderableWidget(Button.builder(Component.empty(),b->{fill=!fill;sync();}).bounds(left,y+105,w,19).build());
 addRenderableWidget(Button.builder(Component.literal("Annuler"),b->onClose()).bounds(left,height-25,w/2-3,20).build());
 addRenderableWidget(Button.builder(Component.literal("Appliquer"),b->{PacketDistributor.sendToServer(new DisplayPacket(pos,doc,mode,category,seconds,brightness,mask,rear,fill));onClose();}).bounds(cx+3,height-25,w/2-3,20).build());sync();
 }
 private void sync(){modeButton.setMessage(Component.literal("Mode : "+MODES[mode]));categoryButton.setMessage(Component.literal("Département : "+DisplayConfig.categoryName(category)));durationButton.setMessage(Component.literal(mode==1?"Durée : "+seconds+" s":"Document précédent / suivant"));brightnessButton.setMessage(Component.literal("Luminosité : "+new int[]{40,70,100}[brightness]+" %"));durationButton.active=mode==1;categoryButton.active=mode!=3;prev.active=next.active=mode!=3;playlistButton.active=mode!=3;fitButton.setMessage(Component.literal(fill?"Format : Remplir (recadrage)":"Format : Ajuster (image entière)"));playlistButton.setMessage(Component.literal("Modifier la playlist ("+Integer.bitCount(mask)+"/29)"));}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
 g.fill(0,0,width,height,0xFF0D1720);g.fill(0,0,width,26,0xFF172B38);g.drawCenteredString(font,rear?"POKÉLAB // FACE ARRIÈRE":"POKÉLAB // FACE AVANT",width/2,8,0x75DED1);
 Catalog.Doc d=Catalog.DOCS.get(doc-1);
 String title=mode==3?"Mode veille — logo PokéLab":d.label();
 g.drawCenteredString(font,font.plainSubstrByWidth(title,width-18),width/2,29,0xE3F3F4);
 int w=Math.max(1,Math.min(width-20,(height-204)*3/2)),h=w*2/3;
 var texture=mode==3?ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"textures/gui/standby.png"):d.hd();
 float light=new float[]{.4f,.7f,1f}[brightness];g.setColor(light,light,light,1);g.blit(texture,(width-w)/2,42,w,h,0f,0f,mode==3?1800:3840,mode==3?1200:2560,mode==3?1800:3840,mode==3?1200:2560);g.setColor(1,1,1,1);super.render(g,mx,my,dt);
 }
 void acceptPlaylist(int mask){this.mask=mask;category=DisplayConfig.CUSTOM;normalize();}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}
