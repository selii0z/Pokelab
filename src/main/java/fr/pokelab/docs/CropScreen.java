package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.function.BiConsumer;

/** The orange frame is fixed; the HD source moves underneath it. */
public final class CropScreen extends Screen {
 private final Screen parent;
 private final Catalog.Doc doc;
 private final float ratio;
 private final boolean rear;
 private final BiConsumer<Boolean,Crop> done;
 private Crop crop;
 private EditBox zoomInput;
 private Button validate;
 private boolean updatingZoom=false;
 private int l,t,r,b,fl,ft,fr,fb,sl,st,sr,sb;
 private boolean resizing=false;private int resizeX,resizeY;
 public CropScreen(Screen parent,Catalog.Doc doc,int span,boolean rear,Crop initial,BiConsumer<Boolean,Crop> done){
  super(Component.literal("Cadrage personnalisé"));this.parent=parent;this.doc=doc;this.ratio=Crop.ratio(span);this.rear=rear;this.done=done;
  crop=(initial.enabled()?initial:Crop.CENTER).clamp(ratio,doc.ratio());
 }
 @Override protected void init(){
  l=8;t=42;r=width-8;b=height-56;
  int aw=Math.max(1,r-l-24),ah=Math.max(1,b-t-16);
  int fh=Math.max(1,Math.min(ah,(int)(aw/ratio))),fw=Math.max(1,Math.round(fh*ratio));
  sl=(l+r-fw)/2;sr=sl+fw;st=(t+b-fh)/2;sb=st+fh;updateFrame();
  int gap=4,w=Math.max(24,(width-24-3*gap)/4),y=height-24,x=12;
  addRenderableWidget(Button.builder(Component.literal("Annuler"),v->onClose()).bounds(x,y,w,20).build());
  addRenderableWidget(Button.builder(Component.literal("Image entière"),v->done.accept(false,Crop.NONE)).bounds(x+w+gap,y,w,20).build());
  addRenderableWidget(Button.builder(Component.literal("Réinitialiser"),v->{crop=Crop.CENTER.clamp(ratio,doc.ratio());updateFrame();syncZoom();}).bounds(x+2*(w+gap),y,w,20).build());
  validate=addRenderableWidget(Button.builder(Component.literal("Valider"),v->done.accept(true,crop.clamp(ratio,doc.ratio()))).bounds(x+3*(w+gap),y,w,20).build());
  addRenderableWidget(Button.builder(Component.literal("-"),v->zoom(1/1.2)).bounds(width/2-65,height-49,22,18).build());
  zoomInput=new EditBox(font,width/2-38,height-49,58,18,Component.literal("Zoom en pourcentage"));
  zoomInput.setMaxLength(4);zoomInput.setFilter(value->value.matches("[0-9]{0,4}"));
  zoomInput.setValue(Integer.toString(Math.round(crop.zoom()*100)));
  zoomInput.setResponder(this::typedZoom);addRenderableWidget(zoomInput);
  addRenderableWidget(Button.builder(Component.literal("+"),v->zoom(1.2)).bounds(width/2+43,height-49,22,18).build());
 }
 private void zoom(double factor){float z=(float)Math.max(1,Math.min(Crop.MAX_ZOOM,crop.zoom()*factor));crop=new Crop(crop.x(),crop.y(),z,crop.areaW(),crop.areaH()).clamp(ratio,doc.ratio());syncZoom();}
 private void syncZoom(){
  if(zoomInput==null)return;
  updatingZoom=true;
  zoomInput.setValue(Integer.toString(Math.round(crop.zoom()*100)));
  zoomInput.setTextColor(0xFFA64B);validate.active=true;
  updatingZoom=false;
 }
 private void typedZoom(String value){
  if(updatingZoom)return;
  int p=0;try{p=Integer.parseInt(value);}catch(NumberFormatException ignored){}
  boolean valid=p>=100&&p<=Math.round(Crop.MAX_ZOOM*100);
  zoomInput.setTextColor(valid?0xFFA64B:0xFF7777);
  validate.active=valid;
  if(valid)crop=new Crop(crop.x(),crop.y(),p/100f,crop.areaW(),crop.areaH()).clamp(ratio,doc.ratio());
 }
 private void updateFrame(){
  int w=Math.max(1,Math.round((sr-sl)*crop.areaW())),h=Math.max(1,Math.round((sb-st)*crop.areaH()));
  fl=(sl+sr-w)/2;fr=fl+w;ft=(st+sb-h)/2;fb=ft+h;
 }
 private static float clampArea(float value){return Math.max(Crop.MIN_AREA,Math.min(1,value));}
 @Override public boolean mouseClicked(double x,double y,int button){
  if(button==1&&inCanvas(x,y)){
   resizeX=(Math.abs(x-fl)<=9||Math.abs(x-fr)<=9)?1:0;
   resizeY=(Math.abs(y-ft)<=9||Math.abs(y-fb)<=9)?1:0;
   if(resizeX==0&&resizeY==0){resizeX=1;resizeY=1;}
   resizing=true;return true;
  }return super.mouseClicked(x,y,button);
 }
 @Override public boolean mouseReleased(double x,double y,int button){if(button==1&&resizing){resizing=false;return true;}return super.mouseReleased(x,y,button);}
 private boolean inCanvas(double x,double y){return x>=l&&x<r&&y>=t&&y<b;}
 @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){if(inCanvas(x,y)&&vertical!=0){zoom(Math.pow(1.16,vertical));return true;}return super.mouseScrolled(x,y,horizontal,vertical);}
 @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
  if(button==1&&resizing){float nw=resizeX==1?clampArea((float)(2*Math.abs(x-(sl+sr)/2.0)/Math.max(1,sr-sl))):crop.areaW();
   float nh=resizeY==1?clampArea((float)(2*Math.abs(y-(st+sb)/2.0)/Math.max(1,sb-st))):crop.areaH();
   crop=new Crop(crop.x(),crop.y(),crop.zoom(),nw,nh).clamp(ratio,doc.ratio());updateFrame();return true;}
  if(button==0&&inCanvas(x,y)){crop=new Crop((float)(crop.x()-dx*crop.width(ratio,doc.ratio())/Math.max(1,fr-fl)),(float)(crop.y()-dy*crop.height(ratio,doc.ratio())/Math.max(1,fb-ft)),crop.zoom(),crop.areaW(),crop.areaH()).clamp(ratio,doc.ratio());return true;}
  return super.mouseDragged(x,y,button,dx,dy);
 }
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
  g.fill(0,0,width,height,0xFF0D1720);g.fill(0,0,width,26,0xFF172B38);
  g.drawCenteredString(font,"CADRAGE // "+(rear?"FACE ARRIÈRE":"FACE AVANT"),width/2,8,0xFFA64B);
  g.drawCenteredString(font,font.plainSubstrByWidth(doc.label(),width-18),width/2,29,0xE3F3F4);
  g.fill(l,t,r,b,0xFF080D12);
  float iw=(fr-fl)/crop.width(ratio,doc.ratio()),ih=(fb-ft)/crop.height(ratio,doc.ratio());
  int x=Math.round((fl+fr)/2f-crop.x()*iw),y=Math.round((ft+fb)/2f-crop.y()*ih);
  g.enableScissor(l,t,r,b);
  g.blit(doc.hd(),x,y,Math.round(iw),Math.round(ih),0f,0f,doc.width(),doc.height(),doc.width(),doc.height());
  int shade=0xAA000000,orange=0xFFFF9C40;
  g.fill(l,t,r,ft,shade);g.fill(l,fb,r,b,shade);g.fill(l,ft,fl,fb,shade);g.fill(fr,ft,r,fb,shade);
  // Outer outline is the physical screen; the inner rectangle is the selected image.
  g.fill(sl,st,sr,st+1,0xFF71828C);g.fill(sl,sb-1,sr,sb,0xFF71828C);g.fill(sl,st,sl+1,sb,0xFF71828C);g.fill(sr-1,st,sr,sb,0xFF71828C);
  g.fill(sl,st,sr,ft,0xF0000000);g.fill(sl,fb,sr,sb,0xF0000000);g.fill(sl,ft,fl,fb,0xF0000000);g.fill(fr,ft,sr,fb,0xF0000000);
  g.fill(fl,ft,fr,ft+1,orange);g.fill(fl,fb-1,fr,fb,orange);g.fill(fl,ft,fl+1,fb,orange);g.fill(fr-1,ft,fr,fb,orange);
  for(int i=1;i<=2;i++){int xx=fl+(fr-fl)*i/3,yy=ft+(fb-ft)*i/3;g.fill(xx,ft+1,xx+1,fb-1,0x55FF9C40);g.fill(fl+1,yy,fr-1,yy+1,0x55FF9C40);}
  for(int xx:new int[]{fl,(fl+fr)/2,fr-1})for(int yy:new int[]{ft,(ft+fb)/2,fb-1})if(xx!=(fl+fr)/2||yy!=(ft+fb)/2)g.fill(xx-2,yy-2,xx+3,yy+3,orange);
  g.disableScissor();
  g.drawString(font,"%",width/2+25,height-44,0xFFA64B);
  if(width>=440)g.drawString(font,"Gauche : déplacer | Droit : taille",10,height-44,0x9CC3CC);
  if(width>=350)g.drawString(font,"100–1000 %",width/2+72,height-44,validate.active?0x9CC3CC:0xFF7777);
  super.render(g,mx,my,dt);
 }
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}
