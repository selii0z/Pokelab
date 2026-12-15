package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.List;

public final class TerminalScreen extends Screen{
 private final BlockPos pos;private final boolean rear;private TerminalState state;private List<TerminalLayout.Hit> hits=List.of();
 private float scale=1;private int ox,oy,pw,ph;private boolean search=false,replaceSearch=false;
 public TerminalScreen(BlockPos pos,boolean rear){super(Component.literal("PokéLab // Écran tactile"));this.pos=pos;this.rear=rear;}
 private DisplayConfig cfg(){
  if(minecraft==null||minecraft.level==null)return null;var s=minecraft.level.getBlockState(pos);if(!(s.getBlock() instanceof DisplayBlock b))return null;
  var base=DisplayBlock.anchor(pos,s);var bs=minecraft.level.getBlockState(base);if(bs.getBlock()!=b||bs.getValue(DisplayBlock.PART)!=0)return null;
  return minecraft.level.getBlockEntity(base) instanceof DisplayConfig d?d:null;
 }
 private boolean editable(){return minecraft!=null&&minecraft.player!=null&&minecraft.player.mayBuild()&&!minecraft.player.isSpectator();}
 @Override protected void init(){
  var c=cfg();if(state==null){state=c==null?new TerminalState():c.terminal(rear).copy();if(state.page==0&&state.favorites==0)for(int id:ClientPreferences.favorites())state.favorites|=1L<<(id-1);}
  int span=c==null?2:TerminalLayout.View.of(c,rear).span();pw=TerminalLayout.width(span);ph=TerminalLayout.height(span);scale=Math.max(.1f,Math.min((width-12f)/pw,(height-30f)/ph));ox=Math.round((width-pw*scale)/2);oy=Math.round((height-26-ph*scale)/2);
 }
 private void savePage(){var c=cfg();if(c!=null&&!c.locked(rear)&&editable()&&state!=null&&state.valid())PacketDistributor.sendToServer(new TerminalPacket(pos,rear,state.copy()));}
 private void settings(TerminalLayout.View v){
  state.doc=v.doc()==30?(rear?cfg().rear().doc():cfg().selected()):v.doc();state.mode=v.mode();state.dept=v.dept();state.seconds=v.seconds();state.brightness=v.brightness();state.mask=v.mask();state.fill=v.fill();state.crop=v.crop();state.cropDoc=state.doc;state.page=2;normalize();
 }
 private void normalize(){var list=DisplayConfig.documents(state.dept,state.mask);if(list.isEmpty()){state.dept=0;list=DisplayConfig.documents(0,state.mask);}int id=state.doc;if(!list.isEmpty()&&list.stream().noneMatch(d->d.id()==id))state.doc=list.getFirst().id();}
 private void crop(boolean fromSettings,TerminalLayout.View v){
  int id=fromSettings?state.doc:state.preview;Catalog.Doc d=Catalog.find(id);if(d==null)return;
  Crop initial=fromSettings&&state.cropDoc==id?state.crop:!fromSettings&&id==v.doc()?v.crop():Crop.NONE;
  minecraft.setScreen(new CropScreen(this,d,v.span(),rear,initial,(useFill,newCrop)->{
   if(fromSettings){state.fill=useFill;state.crop=newCrop;state.cropDoc=id;state.page=2;}
   else{PacketDistributor.sendToServer(new DisplayPacket(pos,id,0,0,30,v.brightness(),DisplayConfig.ALL_MASK,rear,useFill,newCrop));state.page=0;savePage();}
   minecraft.setScreen(this);
  }));
 }
 private void apply(){normalize();if(Catalog.find(state.doc)==null||!DisplayConfig.validMask(state.mask))return;
  PacketDistributor.sendToServer(new DisplayPacket(pos,state.doc,state.mode,state.dept,state.seconds,state.brightness,state.mask,rear,state.fill,state.mode==0&&state.fill&&state.cropDoc==state.doc?state.crop:Crop.NONE));state.page=0;savePage();
 }
 private void toggleLock(DisplayConfig c){if(!editable())return;boolean lock=!c.locked(rear);if(lock)state.page=0;PacketDistributor.sendToServer(new DisplayLockPacket(pos,rear,lock));}
 private void click(TerminalLayout.Hit hit,TerminalLayout.View v,DisplayConfig c){
  if(v.locked()||!editable())return;String a=hit.action();int n=hit.value();search=a.equals("search");
  switch(a){
   case "page"->{if(n==2&&state.page!=2&&state.page!=4&&state.page!=6)settings(v);else{state.page=n;if(n==1)state.offset=0;}}
   case "lock"->toggleLock(c);
   case "manual"->{if(v.mode()==2)PacketDistributor.sendToServer(new DisplayPacket(pos,DisplayConfig.next(v.doc(),v.dept(),v.mask(),n),2,v.dept(),v.seconds(),v.brightness(),v.mask(),rear,v.fill()));}
   case "filter"->{state.filter=n;state.offset=0;}
   case "cycleFilter"->state.page=5;
   case "chooseFilter"->{state.filter=n;state.offset=0;state.page=1;}
   case "chooseDept"->{if(!DisplayConfig.documents(n,state.mask).isEmpty()){state.dept=n;normalize();state.page=2;}}
   case "deptMenu"->state.page=6;
   case "setMode"->state.mode=n;
   case "setBrightness"->state.brightness=n;
   case "setFit"->{if(state.fill!=(n==1)){state.fill=n==1;state.crop=Crop.NONE;}}
   case "search"->{replaceSearch=false;}
   case "clear"->{state.query="";state.offset=0;}
   case "scroll"->state.offset=TerminalLayout.offset(state.offset+n,TerminalLayout.filtered(state).size(),TerminalLayout.pageSize(v.span()));
   case "preview"->{state.preview=n;state.page=3;}
   case "import"->minecraft.setScreen(new ImportScreen(this));
   case "favorite"->{ClientPreferences.toggle(n);if(ClientPreferences.favorites().contains(n))state.favorites|=1L<<(n-1);else state.favorites&=~(1L<<(n-1));}
   case "cropPreview"->crop(false,v);
   case "cropSettings"->crop(true,v);
   case "mode"->state.mode=(state.mode+1)%4;
   case "dept"->{do{state.dept=(state.dept+1)%(DisplayConfig.CUSTOM+1);}while(DisplayConfig.documents(state.dept,state.mask).isEmpty());normalize();}
   case "doc"->state.doc=DisplayConfig.next(state.doc,state.dept,state.mask,n);
   case "duration"->{if(state.mode==1){int[] d=DisplayConfig.DURATIONS;for(int i=0;i<d.length;i++)if(state.seconds==d[i]){state.seconds=d[(i+1)%d.length];break;}}}
   case "brightness"->state.brightness=(state.brightness+1)%3;
   case "fit"->{state.fill=!state.fill;state.crop=Crop.NONE;}
   case "playlist"->{state.page=4;state.offset=0;}
   case "all"->state.mask=n==0?0:DisplayConfig.availableMask();
   case "toggleDoc"->state.mask^=1L<<(n-1);
   case "playlistScroll"->state.offset=TerminalLayout.offset(state.offset+n,Catalog.docs().size(),v.span()!=1?8:16);
   case "acceptPlaylist"->{if(DisplayConfig.validMask(state.mask)&&(state.mask&DisplayConfig.availableMask())!=0){state.dept=DisplayConfig.CUSTOM;state.page=2;normalize();}}
   case "orientation"->{if(v.span()==6)minecraft.setScreen(new OrientationScreen(this,pos,c.tilt(),c.swivel()));}
   case "apply"->apply();
   default->{}
  }
 }
 @Override public boolean mouseClicked(double x,double y,int button){
  if(button!=0)return super.mouseClicked(x,y,button);var c=cfg();if(c==null)return false;
  if(x>=7&&x<=100&&y>=height-22){toggleLock(c);return true;}
  var v=TerminalLayout.View.of(c,rear);
  for(var hit:hits)if(hit.contains((x-ox)/scale,(y-oy)/scale)){click(hit,v,c);return true;}
  search=false;return false;
 }
 @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
  var c=cfg();if(c==null||c.locked(rear)||!editable()||vertical==0)return false;var v=TerminalLayout.View.of(c,rear);
  if(state.page==1){int size=TerminalLayout.pageSize(v.span());state.offset=TerminalLayout.offset(state.offset+(vertical<0?size:-size),TerminalLayout.filtered(state).size(),size);return true;}
  if(state.page==4){int size=v.span()!=1?8:16;state.offset=TerminalLayout.offset(state.offset+(vertical<0?size:-size),Catalog.docs().size(),size);return true;}return false;
 }
 @Override public boolean charTyped(char ch,int modifiers){if(search&&state.page==1&&!Character.isISOControl(ch)){if(replaceSearch){state.query="";replaceSearch=false;}if(state.query.length()<80)state.query+=ch;state.offset=0;return true;}return super.charTyped(ch,modifiers);}
 @Override public boolean keyPressed(int key,int scan,int mods){
  if(key==256){onClose();return true;}
  if(search&&state.page==1){
   if(key==259){if(replaceSearch){state.query="";replaceSearch=false;}else if(!state.query.isEmpty())state.query=state.query.substring(0,state.query.length()-1);state.offset=0;return true;}
   if(key==65&&hasControlDown()){replaceSearch=true;return true;}
   if(key==86&&hasControlDown()){String p=minecraft.keyboardHandler.getClipboard().replaceAll("\\p{Cntrl}","");if(replaceSearch)state.query="";state.query=(state.query+p).substring(0,Math.min(80,state.query.length()+p.length()));replaceSearch=false;state.offset=0;return true;}
   if(key==257||key==335){search=false;return true;}
  }return super.keyPressed(key,scan,mods);
 }
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
  g.fill(0,0,width,height,0xFF080D12);var c=cfg();if(c==null){g.drawCenteredString(font,"Écran indisponible",width/2,height/2,0xFFA8CFD5);return;}
  var v=TerminalLayout.View.of(c,rear);
  g.pose().pushPose();g.pose().translate(ox,oy,0);g.pose().scale(scale,scale,1);
  hits=TerminalLayout.draw(new TerminalLayout.Canvas(){
   public boolean hovered(int x,int y,int w,int h){double px=(mx-ox)/scale,py=(my-oy)/scale;return px>=x&&px<x+w&&py>=y&&py<y+h;}
   public void fill(int x,int y,int w,int h,int color){g.fill(x,y,x+w,y+h,color);}
   public void text(String text,int x,int y,int color,int max){if(max>0)g.drawString(font,TerminalTypography.style(TerminalTypography.fit(text,max)),x,y,color,false);}
   public void image(ResourceLocation tex,int tw,int th,int x,int y,int w,int h,float u0,float v0,float u1,float v1,int light){float l=light/255f;g.setColor(l,l,l,1);g.blit(tex,x,y,w,h,tw*u0,th*v0,Math.max(1,Math.round(tw*(u1-u0))),Math.max(1,Math.round(th*(v1-v0))),tw,th);g.setColor(1,1,1,1);}
  },v,state);
  g.pose().popPose();
  int ly=height-18,lx=9,lc=v.locked()?0xFF96A8B1:0xFFFFA64B;
  g.fill(lx,ly+5,lx+9,ly+12,lc);g.fill(lx+2,ly+7,lx+7,ly+10,0xFF17212B);
  if(v.locked()){g.fill(lx+2,ly+1,lx+7,ly+2,lc);g.fill(lx+1,ly+2,lx+3,ly+5,lc);g.fill(lx+6,ly+2,lx+8,ly+5,lc);}else{g.fill(lx+4,ly,lx+9,ly+1,lc);g.fill(lx+3,ly+1,lx+5,ly+5,lc);g.fill(lx+8,ly+1,lx+10,ly+3,lc);}
  g.drawString(font,TerminalTypography.style(v.locked()?"Déverrouiller":"Verrouiller"),23,height-16,lc,false);
  String info="Échap : quitter et conserver la page";g.drawString(font,TerminalTypography.style(info),Math.max(108,width-TerminalTypography.width(info)-8),height-16,0xFFA8CFD5,false);
 }
 @Override public void onClose(){savePage();minecraft.setScreen(null);}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}
