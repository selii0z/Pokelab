package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;
public final class PosterScreen extends Screen {
 private final LibraryScreen parent;
 private final List<Catalog.Doc> docs;
 private int index;
 private net.minecraft.core.BlockPos displayPos;
 private int displayCategory,displaySeconds,displayBrightness;
 private long displayMask;
 private boolean manual=false,rear=false,fill=false;
 private double zoom=1,panX=0,panY=0;
 private Button favorite,prev,next;
 public PosterScreen(LibraryScreen parent,List<Catalog.Doc> docs,int index){super(Component.literal("Document"));this.parent=parent;this.docs=List.copyOf(docs);this.index=index;}
 public PosterScreen(LibraryScreen parent,List<Catalog.Doc> docs,int index,net.minecraft.core.BlockPos pos,int category,int seconds,int brightness,long mask,boolean rear,boolean fill){this(parent,docs,index,pos,category,seconds,brightness,mask,true,rear,fill);}
 public PosterScreen(LibraryScreen parent,List<Catalog.Doc> docs,int index,net.minecraft.core.BlockPos pos,int category,int seconds,int brightness,long mask,boolean manual,boolean rear,boolean fill){this(parent,docs,index);displayPos=pos;displayCategory=category;displaySeconds=seconds;displayBrightness=brightness;displayMask=mask;this.manual=manual;this.rear=rear;this.fill=fill;}
 private Catalog.Doc doc(){return docs.get(index);}
 @Override protected void init(){
 int y=height-26;
 addRenderableWidget(Button.builder(Component.literal("Retour"),b->onClose()).bounds(6,y,48,20).build());
 prev=addRenderableWidget(Button.builder(Component.literal("<"),b->navigate(-1)).bounds(58,y,22,20).build());
 next=addRenderableWidget(Button.builder(Component.literal(">"),b->navigate(1)).bounds(84,y,22,20).build());
 addRenderableWidget(Button.builder(Component.literal("-"),b->setZoom(zoom/1.3)).bounds(width/2-40,y,23,20).build());
 addRenderableWidget(Button.builder(Component.literal("Fit"),b->{zoom=1;panX=panY=0;}).bounds(width/2-14,y,28,20).build());
 addRenderableWidget(Button.builder(Component.literal("+"),b->setZoom(zoom*1.3)).bounds(width/2+17,y,23,20).build());
 if(displayPos!=null)addRenderableWidget(Button.builder(Component.literal(rear?"Afficher au dos":"Afficher devant"),b->openCrop()).bounds(width/2-52,22,104,20).build());
 favorite=addRenderableWidget(Button.builder(Component.empty(),b->{int id=doc().id();ClientPreferences.toggle(id);sync();}).bounds(width-78,y,72,20).build());sync();
 }
 private void openCrop(){
  if(minecraft.level==null||displayPos==null)return;
  var s=minecraft.level.getBlockState(displayPos);if(!(s.getBlock() instanceof DisplayBlock block))return;
  var cfg=minecraft.level.getBlockEntity(DisplayBlock.anchor(displayPos,s)) instanceof DisplayConfig d?d:null;
  int shown=rear&&cfg!=null?cfg.rear().visibleDoc():s.getValue(DisplayBlock.DOC);
  Crop initial=cfg!=null&&shown==doc().id()?cfg.crop(rear):Crop.NONE;
  minecraft.setScreen(new CropScreen(this,doc(),block.span(),rear,initial,(useFill,crop)->{
   net.neoforged.neoforge.network.PacketDistributor.sendToServer(new DisplayPacket(displayPos,doc().id(),0,0,30,displayBrightness,displayMask,rear,useFill,crop));minecraft.setScreen(null);
  }));
 }
 private void sync(){favorite.setMessage(Component.literal(ClientPreferences.favorites().contains(doc().id())?"* Favori":"Favori"));prev.active=index>0;next.active=index+1<docs.size();}
 private void navigate(int n){index=Math.max(0,Math.min(docs.size()-1,index+n));zoom=1;panX=panY=0;sync();if(displayPos!=null&&manual)net.neoforged.neoforge.network.PacketDistributor.sendToServer(new DisplayPacket(displayPos,doc().id(),2,displayCategory,displaySeconds,displayBrightness,displayMask,rear,fill));}
 private void setZoom(double value){zoom=Math.max(1,Math.min(10,value));if(zoom==1)panX=panY=0;}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
 g.fill(0,0,width,height,0xFF0D1720);g.drawString(font,font.plainSubstrByWidth(doc().label(),width-105),10,8,0x74DED1);g.drawString(font,String.format(java.util.Locale.ROOT,"%d/%d  %d%%",index+1,docs.size(),(int)(zoom*100)),width-90,8,0xA8CFD5);
 int left=8,top=displayPos!=null?46:22,right=width-8,bottom=height-32,vw=right-left,vh=bottom-top;
 double scale=Math.min(vw/(double)doc().width(),vh/(double)doc().height())*zoom;int w=(int)(doc().width()*scale),h=(int)(doc().height()*scale);
 double maxX=Math.max(0,(w-vw)/2.0),maxY=Math.max(0,(h-vh)/2.0);panX=Math.max(-maxX,Math.min(maxX,panX));panY=Math.max(-maxY,Math.min(maxY,panY));
 int x=left+(vw-w)/2+(int)panX,y=top+(vh-h)/2+(int)panY;
 g.enableScissor(left,top,right,bottom);g.blit(doc().hd(),x,y,w,h,0f,0f,doc().width(),doc().height(),doc().width(),doc().height());g.disableScissor();super.render(g,mx,my,dt);
 }
 @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){if(y>22&&y<height-32){setZoom(zoom*Math.pow(1.2,vertical));return true;}return super.mouseScrolled(x,y,horizontal,vertical);}
 @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){if(button==0&&y>22&&y<height-32&&zoom>1){panX+=dx;panY+=dy;return true;}return super.mouseDragged(x,y,button,dx,dy);}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}
