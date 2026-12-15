package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.function.BiConsumer;

/** Left button captures exactly one drag gesture: resize handle or source pan. */
public final class CropScreen extends Screen{
 private final Screen parent;private final Catalog.Doc doc;private final float ratio;private final boolean rear;private final BiConsumer<Boolean,Crop> done;
 private Crop crop;
 private final EditBox[] fields=new EditBox[5];private final boolean[] valid={true,true,true,true,true};
 private Button validate,mode;private boolean syncing;private int l,t,r,b,fl,ft,fr,fb,sl,st,sr,sb;
 private double imageX,imageY,imageW,imageH,startImageX,startImageY;private int drag=0,hx=0,hy=0;private double startX,startY;private int startL,startR,startT,startB;private Crop startCrop;
 private final String[] labels={"Zoom %","Largeur %","Hauteur %","X %","Y %"};
 public CropScreen(Screen parent,Catalog.Doc doc,int span,boolean rear,Crop initial,BiConsumer<Boolean,Crop> done){
  super(Component.literal("Cadrage personnalisé"));this.parent=parent;this.doc=doc;this.ratio=Crop.ratio(span);this.rear=rear;this.done=done;
  crop=(initial.enabled()?initial:Crop.CENTER).clamp(ratio,doc.ratio());
 }
 @Override protected void init(){
  l=8;t=42;r=width-8;b=Math.max(t+12,height-102);
  int aw=Math.max(1,r-l-24),ah=Math.max(1,b-t-16);
  int fh=Math.max(1,Math.min(ah,(int)(aw/ratio))),fw=Math.max(1,Math.round(fh*ratio));
  sl=(l+r-fw)/2;sr=sl+fw;st=(t+b-fh)/2;sb=st+fh;updateFrame();restoreImage();
  int gap=4,w=Math.max(20,(width-24-3*gap)/4),y=height-24,x=12;
  addRenderableWidget(Button.builder(Component.literal("Annuler"),v->onClose()).bounds(x,y,w,20).build());
  addRenderableWidget(Button.builder(Component.literal("Image entière"),v->done.accept(false,Crop.NONE)).bounds(x+w+gap,y,w,20).build());
  addRenderableWidget(Button.builder(Component.literal("Réinitialiser"),v->{crop=Crop.CENTER.clamp(ratio,doc.ratio());updateFrame();restoreImage();sync();}).bounds(x+2*(w+gap),y,w,20).build());
  validate=addRenderableWidget(Button.builder(Component.literal("Valider"),v->done.accept(true,crop.clamp(ratio,doc.ratio()))).bounds(x+3*(w+gap),y,w,20).build());
  int fw2=Math.min(88,Math.max(36,(width-32)/5-5)),total=fw2*5+4*5,fx=(width-total)/2;
  for(int i=0;i<5;i++){final int index=i;EditBox e=new EditBox(font,fx+i*(fw2+5),height-78,fw2,18,Component.literal(labels[i]));e.setMaxLength(4);e.setFilter(s->s.matches("[0-9]{0,4}"));fields[i]=e;addRenderableWidget(e);e.setResponder(s->typed(index,s));}
  int mw=Math.min(190,width-24);mode=addRenderableWidget(Button.builder(Component.empty(),v->toggleStretch()).bounds((width-mw)/2,height-51,mw,20).build());
  sync();
 }
 private void toggleStretch(){
  if(!crop.stretch()){
   // Start with the visible proportions of the whole source image when entering Stretch.
   float aw=Math.min(1f,doc.ratio()/ratio),ah=Math.min(1f,ratio/doc.ratio());
   crop=new Crop(.5f,.5f,1,Math.max(Crop.MIN_AREA,aw),Math.max(Crop.MIN_AREA,ah),crop.outX(),crop.outY(),true);
  }else crop=crop.region(crop.areaW(),crop.areaH(),crop.outX(),crop.outY(),false);
  crop=crop.clamp(ratio,doc.ratio());updateFrame();restoreImage();sync();
 }
 private void restoreImage(){
  imageW=(fr-fl)/(double)crop.width(ratio,doc.ratio());imageH=(fb-ft)/(double)crop.height(ratio,doc.ratio());
  imageX=(fl+fr)/2.0-crop.x()*imageW;imageY=(ft+fb)/2.0-crop.y()*imageH;
 }
 private void capture(){
  if(imageW<=0||imageH<=0)return;
  float cx=(float)(((fl+fr)/2.0-imageX)/imageW),cy=(float)(((ft+fb)/2.0-imageY)/imageH);
  crop=new Crop(cx,cy,crop.zoom(),crop.areaW(),crop.areaH(),crop.outX(),crop.outY(),crop.stretch(),(float)((fr-fl)/imageW),(float)((fb-ft)/imageH));
 }
 private void absoluteZoom(float z){
  double factor=z/crop.zoom(),cx=(fl+fr)/2.0,cy=(ft+fb)/2.0;
  imageX=cx+(imageX-cx)*factor;imageY=cy+(imageY-cy)*factor;imageW*=factor;imageH*=factor;
  crop=crop.source(crop.x(),crop.y(),z);capture();
 }
 private void region(float w,float h,float px,float py){
  Crop previous=crop;crop=crop.region(w,h,px,py,crop.stretch());updateFrame();
  if(crop.stretch()){crop=new Crop(previous.x(),previous.y(),previous.zoom(),w,h,px,py,true,previous.width(ratio,doc.ratio()),previous.height(ratio,doc.ratio()));restoreImage();}else capture();
 }
 private int percent(int i){return Math.round(100*switch(i){case 0->crop.zoom();case 1->crop.areaW();case 2->crop.areaH();case 3->crop.outX();default->crop.outY();});}
 private void sync(){updateFrame();syncing=true;for(int i=0;i<5;i++){if(fields[i]!=null){fields[i].setValue(Integer.toString(percent(i)));fields[i].setTextColor(0xFFA64B);}valid[i]=true;}syncing=false;if(validate!=null)validate.active=true;if(mode!=null)mode.setMessage(Component.literal(crop.stretch()?"Mode : Étirement libre":"Mode : Cadrage sans déformation"));}
 private void typed(int i,String value){
  if(syncing)return;int n=-1;try{n=Integer.parseInt(value);}catch(NumberFormatException ignored){}
  int min=i==0?100:i<3?15:0,max=i==0?1000:100;
  valid[i]=n>=min&&n<=max;fields[i].setTextColor(valid[i]?0xFFA64B:0xFF7777);
  validate.active=true;for(boolean v:valid)validate.active&=v;
  if(!valid[i])return;float f=n/100f;
  switch(i){case 0->absoluteZoom(f);case 1->region(f,crop.areaH(),crop.outX(),crop.outY());case 2->region(crop.areaW(),f,crop.outX(),crop.outY());case 3->region(crop.areaW(),crop.areaH(),f,crop.outY());default->region(crop.areaW(),crop.areaH(),crop.outX(),f);}
 }
 private void zoom(double factor){absoluteZoom((float)Math.max(1,Math.min(Crop.MAX_ZOOM,crop.zoom()*factor)));sync();}
 private void updateFrame(){int w=Math.max(1,Math.round((sr-sl)*crop.areaW())),h=Math.max(1,Math.round((sb-st)*crop.areaH()));fl=sl+Math.round((sr-sl-w)*crop.outX());ft=st+Math.round((sb-st-h)*crop.outY());fr=fl+w;fb=ft+h;}
 private static float clamp(float x,float lo,float hi){return Math.max(lo,Math.min(hi,x));}
 private boolean inCanvas(double x,double y){return x>=l&&x<r&&y>=t&&y<b;}
 private int[] handle(double x,double y){
  int[] xs={fl,(fl+fr)/2,fr},ys={ft,(ft+fb)/2,fb};double best=100;int ax=0,ay=0;
  for(int i=0;i<3;i++)for(int j=0;j<3;j++){if(i==1&&j==1)continue;double d=Math.pow(x-xs[i],2)+Math.pow(y-ys[j],2);if(d<=49&&d<best){best=d;ax=i-1;ay=j-1;}}
  return new int[]{ax,ay};
 }
 @Override public boolean mouseClicked(double x,double y,int button){
  if(inCanvas(x,y)){
   if(button!=0){drag=0;return true;}
   int[] h=handle(x,y);hx=h[0];hy=h[1];drag=hx!=0||hy!=0?2:hasShiftDown()?3:1;
   startX=x;startY=y;startL=fl;startR=fr;startT=ft;startB=fb;startCrop=crop;startImageX=imageX;startImageY=imageY;setFocused(null);return true;
  }return super.mouseClicked(x,y,button);
 }
 @Override public boolean mouseReleased(double x,double y,int button){if(button==0&&drag!=0){drag=0;return true;}return super.mouseReleased(x,y,button);}
 private void setRect(float a,float c,float d,float e){
  float aw=(c-a)/Math.max(1,sr-sl),ah=(e-d)/Math.max(1,sb-st);
  float px=aw>=.9999f?.5f:clamp((a-sl)/((sr-sl)*(1-aw)),0,1),py=ah>=.9999f?.5f:clamp((d-st)/((sb-st)*(1-ah)),0,1);
  crop=startCrop;region(clamp(aw,Crop.MIN_AREA,1),clamp(ah,Crop.MIN_AREA,1),px,py);sync();
 }
 @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
  if(button!=0)return true;
  if(drag==0)return super.mouseDragged(x,y,button,dx,dy);
  float mx=(float)(x-startX),my=(float)(y-startY);
  if(drag==2){float a=startL,c=startR,d=startT,e=startB,minW=(sr-sl)*Crop.MIN_AREA,minH=(sb-st)*Crop.MIN_AREA;
   if(hx<0)a=clamp(startL+mx,sl,c-minW);if(hx>0)c=clamp(startR+mx,a+minW,sr);
   if(hy<0)d=clamp(startT+my,st,e-minH);if(hy>0)e=clamp(startB+my,d+minH,sb);
   setRect(a,c,d,e);
  }else if(drag==3){float a=clamp(startL+mx,sl,sr-(startR-startL)),d=clamp(startT+my,st,sb-(startB-startT));setRect(a,a+startR-startL,d,d+startB-startT);}
  else{imageX=startImageX+mx;imageY=startImageY+my;capture();}
  return true;
 }
 @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){if(inCanvas(x,y)&&vertical!=0){zoom(Math.pow(1.16,vertical));return true;}return super.mouseScrolled(x,y,horizontal,vertical);}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
  g.fill(0,0,width,height,0xFF0D1720);g.fill(0,0,width,26,0xFF172B38);
  g.drawCenteredString(font,"CADRAGE // "+(rear?"FACE ARRIÈRE":"FACE AVANT"),width/2,8,0xFFA64B);
  g.drawCenteredString(font,font.plainSubstrByWidth(doc.label(),width-18),width/2,29,0xE3F3F4);g.fill(l,t,r,b,0xFF080D12);
  g.enableScissor(l,t,r,b);g.blit(doc.hd(),(int)Math.round(imageX),(int)Math.round(imageY),Math.max(1,(int)Math.round(imageW)),Math.max(1,(int)Math.round(imageH)),0f,0f,doc.width(),doc.height(),doc.width(),doc.height());
  int shade=0xAA000000,orange=0xFFFF9C40;
  g.fill(l,t,r,ft,shade);g.fill(l,fb,r,b,shade);g.fill(l,ft,fl,fb,shade);g.fill(fr,ft,r,fb,shade);
  // Keep the full source visible under the translucent mask, including outside the frame.
  g.fill(sl,st,sr,st+1,0xFF71828C);g.fill(sl,sb-1,sr,sb,0xFF71828C);g.fill(sl,st,sl+1,sb,0xFF71828C);g.fill(sr-1,st,sr,sb,0xFF71828C);
  g.fill(fl,ft,fr,ft+1,orange);g.fill(fl,fb-1,fr,fb,orange);g.fill(fl,ft,fl+1,fb,orange);g.fill(fr-1,ft,fr,fb,orange);
  for(int i=1;i<=2;i++){int xx=fl+(fr-fl)*i/3,yy=ft+(fb-ft)*i/3;g.fill(xx,ft+1,xx+1,fb-1,0x55FF9C40);g.fill(fl+1,yy,fr-1,yy+1,0x55FF9C40);}
  int[] hh=handle(mx,my);int[] xs={fl,(fl+fr)/2,fr},ys={ft,(ft+fb)/2,fb};
  for(int i=0;i<3;i++)for(int j=0;j<3;j++){if(i==1&&j==1)continue;int xx=xs[i],yy=ys[j],color=(hh[0]==i-1&&hh[1]==j-1)?0xFFFFFFFF:orange;g.fill(xx-3,yy-3,xx+4,yy+4,0xFF111820);g.fill(xx-2,yy-2,xx+3,yy+3,color);}
  g.disableScissor();
  for(int i=0;i<5;i++)if(fields[i]!=null)g.drawCenteredString(font,labels[i],fields[i].getX()+fields[i].getWidth()/2,height-90,0xFFA8CFD5);
  super.render(g,mx,my,dt);
 }
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}