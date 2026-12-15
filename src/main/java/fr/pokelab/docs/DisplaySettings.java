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
 private final LibraryScreen parent;
 private boolean fill;
 private Crop crop=Crop.NONE;
 private int cropDoc=0;
 private Button cropButton;
 private Button fitButton;
 private int doc,mode,category,seconds,brightness;
 private long mask=DisplayConfig.ALL_MASK;
 private Button modeButton,categoryButton,durationButton,brightnessButton,prev,next,playlistButton;
 private static final String[] MODES={"Fixe","Diaporama","Manuel","Veille"};
 public DisplaySettings(BlockPos pos,int doc,boolean auto,int brightness,DisplayConfig config,boolean rear,LibraryScreen parent){super(Component.literal("Configuration écran"));this.pos=pos;this.rear=rear;this.parent=parent;this.doc=doc==30?(config==null?1:config.selected()):doc;this.brightness=brightness;mode=doc==30?3:auto?1:0;category=0;seconds=30;if(config!=null){if(mode!=3)mode=auto?1:(config.mode()==2?2:0);category=config.category();seconds=config.seconds();mask=config.mask();fill=config.frontFill();if(rear){var r=config.rear();this.doc=r.doc();mode=r.mode();category=r.category();seconds=r.seconds();this.brightness=r.brightness();mask=r.mask();fill=r.fill();}crop=config.crop(rear);cropDoc=this.doc;}normalize();}
 private void normalize(){var list=DisplayConfig.documents(category,mask);if(list.isEmpty()){category=0;list=DisplayConfig.documents(0,mask);}if(list.stream().noneMatch(d->d.id()==doc))doc=list.getFirst().id();}
 @Override protected void init(){
 boolean wide=width>=360;
 int w=wide?Math.min(220,width/2-12):Math.min(250,width-16),left=wide?8:(width-w)/2,cx=left+w/2;
 int step=Math.min(21,Math.max(14,(height-60)/7)),bh=step-2,y=wide?32:Math.max(26,height-7*step-31);
 modeButton=addRenderableWidget(Button.builder(Component.empty(),b->{mode=(mode+1)%4;sync();}).bounds(left,y,w,bh).build());
 categoryButton=addRenderableWidget(Button.builder(Component.empty(),b->{do{category=(category+1)%(DisplayConfig.CUSTOM+1);}while(DisplayConfig.documents(category,mask).isEmpty());normalize();sync();}).bounds(left,y+step,w,bh).build());
 prev=addRenderableWidget(Button.builder(Component.literal("<"),b->{doc=DisplayConfig.next(doc,category,mask,-1);}).bounds(left,y+2*step,27,bh).build());
 durationButton=addRenderableWidget(Button.builder(Component.empty(),b->{int[] d=DisplayConfig.DURATIONS;for(int i=0;i<d.length;i++)if(seconds==d[i]){seconds=d[(i+1)%d.length];break;}sync();}).bounds(left+31,y+2*step,w-62,bh).build());
 next=addRenderableWidget(Button.builder(Component.literal(">"),b->{doc=DisplayConfig.next(doc,category,mask,1);}).bounds(left+w-27,y+2*step,27,bh).build());
 brightnessButton=addRenderableWidget(Button.builder(Component.empty(),b->{brightness=(brightness+1)%3;sync();}).bounds(left,y+3*step,w,bh).build());
 playlistButton=addRenderableWidget(Button.builder(Component.empty(),b->minecraft.setScreen(new PlaylistScreen(this,mask))).bounds(left,y+4*step,w,bh).build());
 fitButton=addRenderableWidget(Button.builder(Component.empty(),b->{fill=!fill;crop=Crop.NONE;sync();}).bounds(left,y+5*step,w,bh).build());
 cropButton=addRenderableWidget(Button.builder(Component.literal("Modifier le cadrage"),b->openCrop()).bounds(left,y+6*step,w,bh).build());
 addRenderableWidget(Button.builder(Component.literal("Annuler"),b->onClose()).bounds(left,height-25,w/2-3,20).build());
 addRenderableWidget(Button.builder(Component.literal("Appliquer"),b->{PacketDistributor.sendToServer(new DisplayPacket(pos,doc,mode,category,seconds,brightness,mask,rear,fill,mode==0&&fill&&doc==cropDoc?crop:Crop.NONE));minecraft.setScreen(null);}).bounds(cx+3,height-25,w/2-3,20).build());sync();
 }
 private void sync(){cropButton.active=mode==0;modeButton.setMessage(Component.literal("Mode : "+MODES[mode]));categoryButton.setMessage(Component.literal("Département : "+DisplayConfig.categoryName(category)));durationButton.setMessage(Component.literal(mode==1?"Durée : "+seconds+" s":"Document précédent / suivant"));brightnessButton.setMessage(Component.literal("Luminosité : "+new int[]{40,70,100}[brightness]+" %"));durationButton.active=mode==1;categoryButton.active=mode!=3;prev.active=next.active=mode!=3;playlistButton.active=mode!=3;fitButton.setMessage(Component.literal(fill?(mode==0&&crop.enabled()&&doc==cropDoc?"Format : Cadrage personnalisé":"Format : Remplir (recadrage)"):"Format : Ajuster (image entière)"));playlistButton.setMessage(Component.literal("Modifier la playlist ("+Long.bitCount(mask&DisplayConfig.availableMask())+"/"+Catalog.docs().size()+")"));}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
 g.fill(0,0,width,height,0xFF0D1720);g.fill(0,0,width,26,0xFF172B38);g.drawCenteredString(font,rear?"POKÉLAB // FACE ARRIÈRE":"POKÉLAB // FACE AVANT",width/2,8,0x75DED1);
 Catalog.Doc d=Catalog.byId(doc);
 String title=mode==3?"Mode veille — logo PokéLab":d.label();
 boolean wide=width>=360;int step=Math.min(21,Math.max(14,(height-60)/6));
 int left=wide?Math.min(220,width/2-12)+20:8,area=width-left-8;
 int bottom=wide?height-30:Math.max(26,height-6*step-31)-4;
 int avail=bottom-45;
 if(avail>10){g.drawCenteredString(font,font.plainSubstrByWidth(title,area),left+area/2,29,0xE3F3F4);
 float ratio=mode==3?1.5f:d.ratio();int w=Math.max(1,Math.min(area,(int)(avail*ratio))),h=Math.max(1,(int)(w/ratio));
 var texture=mode==3?ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"textures/gui/standby.png"):d.hd();
 float light=new float[]{.4f,.7f,1f}[brightness];g.setColor(light,light,light,1);g.blit(texture,left+(area-w)/2,45,w,h,0f,0f,mode==3?1800:d.width(),mode==3?1200:d.height(),mode==3?1800:d.width(),mode==3?1200:d.height());g.setColor(1,1,1,1);}super.render(g,mx,my,dt);
 }
 private void openCrop(){
  if(minecraft.level==null)return;
  var s=minecraft.level.getBlockState(pos);if(!(s.getBlock() instanceof DisplayBlock block))return;
  minecraft.setScreen(new CropScreen(this,Catalog.byId(doc),block.span(),rear,doc==cropDoc?crop:Crop.NONE,(useFill,newCrop)->{fill=useFill;crop=newCrop;cropDoc=doc;minecraft.setScreen(this);}));
 }
 void acceptPlaylist(long mask){this.mask=mask;category=DisplayConfig.CUSTOM;normalize();}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}
