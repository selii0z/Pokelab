package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

public final class DisplayViewScreen extends Screen{
 private final BlockPos pos;
 private final boolean rear;
 private Button lock,library,settings,previous,next;
 private record View(int span,int doc,int mode,int category,int seconds,int brightness,long mask,boolean fill,Crop crop,boolean locked){}
 public DisplayViewScreen(BlockPos pos,boolean rear){super(Component.literal("Consultation écran"));this.pos=pos;this.rear=rear;}
 private View view(){
  if(minecraft==null||minecraft.level==null)return null;
  var clicked=minecraft.level.getBlockState(pos);if(!(clicked.getBlock() instanceof DisplayBlock block))return null;
  var base=DisplayBlock.anchor(pos,clicked);var s=minecraft.level.getBlockState(base);
  if(s.getBlock()!=block||s.getValue(DisplayBlock.PART)!=0)return null;
  if(!(minecraft.level.getBlockEntity(base) instanceof DisplayConfig cfg))return null;
  if(rear){var f=cfg.rear();return new View(block.span(),f.visibleDoc(),f.mode(),f.category(),f.seconds(),f.brightness(),f.mask(),f.fill(),f.mode()==0?cfg.crop(true):Crop.NONE,cfg.locked(true));}
  int mode=s.getValue(DisplayBlock.DOC)==30?3:s.getValue(DisplayBlock.AUTO)?1:cfg.mode();
  return new View(block.span(),s.getValue(DisplayBlock.DOC),mode,cfg.category(),cfg.seconds(),s.getValue(DisplayBlock.BRIGHTNESS),cfg.mask(),cfg.frontFill(),mode==0?cfg.crop(false):Crop.NONE,cfg.locked(false));
 }
 private boolean editable(){return minecraft!=null&&minecraft.player!=null&&minecraft.player.mayBuild()&&!minecraft.player.isSpectator();}
 @Override protected void init(){
  int y=height-25;
  lock=addRenderableWidget(Button.builder(Component.empty(),b->{var v=view();if(v!=null&&editable())PacketDistributor.sendToServer(new DisplayLockPacket(pos,rear,!v.locked()));}).bounds(7,y,22,20).build());
  library=addRenderableWidget(Button.builder(Component.literal("Bibliothèque"),b->{var v=view();if(v!=null&&!v.locked()&&editable())minecraft.setScreen(new LibraryScreen(pos,v.brightness(),rear,v.fill()));}).bounds(34,y,80,20).build());
  settings=addRenderableWidget(Button.builder(Component.literal("Paramètres"),b->{var v=view();if(v!=null&&!v.locked()&&editable()){
   var s=minecraft.level.getBlockState(pos);var cfg=minecraft.level.getBlockEntity(DisplayBlock.anchor(pos,s)) instanceof DisplayConfig d?d:null;
   var parent=new LibraryScreen(pos,v.brightness(),rear,v.fill());minecraft.setScreen(new DisplaySettings(pos,v.doc(),v.mode()==1,v.brightness(),cfg,rear,parent));
  }}).bounds(118,y,77,20).build());
  previous=addRenderableWidget(Button.builder(Component.literal("<"),b->navigate(-1)).bounds(width-54,y,22,20).build());
  next=addRenderableWidget(Button.builder(Component.literal(">"),b->navigate(1)).bounds(width-28,y,22,20).build());
  sync(view());
 }
 private void navigate(int direction){var v=view();if(v==null||v.locked()||!editable()||v.mode()!=2)return;int doc=DisplayConfig.next(v.doc(),v.category(),v.mask(),direction);PacketDistributor.sendToServer(new DisplayPacket(pos,doc,2,v.category(),v.seconds(),v.brightness(),v.mask(),rear,v.fill()));}
 private void sync(View v){
  boolean open=v!=null&&!v.locked()&&editable();
  lock.active=v!=null&&editable();
  lock.setTooltip(Tooltip.create(Component.literal(v!=null&&!v.locked()?"Verrouiller cette face":"Déverrouiller cette face")));
  library.visible=settings.visible=open;
  previous.visible=next.visible=open&&v.mode()==2;
 }
 @Override public void tick(){super.tick();sync(view());}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
  var v=view();g.fill(0,0,width,height,0xFF080D12);
  if(v!=null){
   float ratio=Crop.ratio(v.span());int h=Math.max(1,Math.min(height-35,(int)((width-18)/ratio))),w=Math.max(1,(int)(h*ratio)),x=(width-w)/2,y=3+(height-35-h)/2;
   g.fill(x-2,y-2,x+w+2,y+h+2,0xFF30363B);g.fill(x,y,x+w,y+h,0xFF101316);
   var doc=Catalog.find(v.doc());boolean standby=v.doc()==30;
   if(doc!=null||standby){
    var tex=standby?ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"textures/gui/standby.png"):doc.hd();
    int tw=standby?1800:doc.width(),th=standby?1200:doc.height();
    var p=DisplayProjection.of(ratio,(float)tw/th,v.fill(),standby?Crop.NONE:v.crop());
    int l=x+Math.round(w*p.left()),t=y+Math.round(h*p.top()),r=x+Math.round(w*p.right()),b=y+Math.round(h*p.bottom());
    float u=tw*p.u0(),vv=th*p.v0();int sw=Math.max(1,Math.round(tw*(p.u1()-p.u0()))),sh=Math.max(1,Math.round(th*(p.v1()-p.v0())));
    float light=new float[]{102/255f,179/255f,1f}[v.brightness()];
    g.enableScissor(x,y,x+w,y+h);g.setColor(light,light,light,1);g.blit(tex,l,t,Math.max(1,r-l),Math.max(1,b-t),u,vv,sw,sh,tw,th);g.setColor(1,1,1,1);g.disableScissor();
   }else g.drawCenteredString(font,"Chargement de l'image...",width/2,height/2,0xA8CFD5);
  }else g.drawCenteredString(font,"Écran indisponible",width/2,height/2,0xA8CFD5);
  super.render(g,mx,my,dt);
  boolean closed=v==null||v.locked();int c=closed?0xFF96A8B1:0xFFFFA64B;int lx=14,ly=height-20;
  g.fill(lx,ly+5,lx+9,ly+12,c);g.fill(lx+2,ly+7,lx+7,ly+10,0xFF17212B);
  if(closed){g.fill(lx+2,ly+1,lx+7,ly+2,c);g.fill(lx+1,ly+2,lx+3,ly+5,c);g.fill(lx+6,ly+2,lx+8,ly+5,c);}
  else{g.fill(lx+4,ly,lx+9,ly+1,c);g.fill(lx+3,ly+1,lx+5,ly+5,c);g.fill(lx+8,ly+1,lx+10,ly+3,c);}
 }
 @Override public void onClose(){minecraft.setScreen(null);}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}