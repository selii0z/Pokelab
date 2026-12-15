package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.text.Normalizer;
public final class LibraryScreen extends Screen {
 private net.minecraft.core.BlockPos target;
 private int brightness=2;
 private boolean rear=false,fill=false;
 public LibraryScreen(net.minecraft.core.BlockPos target,int brightness,boolean rear,boolean fill){this();this.target=target;this.brightness=brightness;this.rear=rear;this.fill=fill;}
 private DisplayConfig.Face currentFace(){
  if(target==null||minecraft==null||minecraft.level==null)return null;
  var s=minecraft.level.getBlockState(target);if(!(s.getBlock() instanceof DisplayBlock))return null;
  var base=DisplayBlock.anchor(target,s);
  var cfg=minecraft.level.getBlockEntity(base) instanceof DisplayConfig d?d:null;
  if(rear&&cfg!=null)return cfg.rear();
  int doc=s.getValue(DisplayBlock.DOC),mode=doc==30?3:s.getValue(DisplayBlock.AUTO)?1:cfg!=null?cfg.mode():0;
  return new DisplayConfig.Face(doc==30?(cfg==null?1:cfg.selected()):doc,mode,cfg!=null?cfg.category():0,cfg!=null?cfg.seconds():30,s.getValue(DisplayBlock.BRIGHTNESS),cfg!=null?cfg.mask():DisplayConfig.ALL_MASK,cfg!=null&&cfg.frontFill(),0);
 }
 void openSettings(){
  var f=currentFace();if(f==null)return;
  var s=minecraft.level.getBlockState(target);
  var cfg=minecraft.level.getBlockEntity(DisplayBlock.anchor(target,s)) instanceof DisplayConfig d?d:null;
  minecraft.setScreen(new DisplaySettings(target,f.visibleDoc(),f.mode()==1,f.brightness(),cfg,rear,this));
 }
 void showDisplay(){var mc=net.minecraft.client.Minecraft.getInstance();if(target!=null)mc.setScreen(new DisplayViewScreen(target,rear));else mc.setScreen(null);}
 @Override public void onClose(){showDisplay();}
 private void openCurrent(){if(target!=null){showDisplay();return;}
  var f=currentFace();if(f==null||f.visibleDoc()==30)return;
  var list=f.mode()==2?DisplayConfig.documents(f.category(),f.mask()):Catalog.docs();
  int i=0;for(int k=0;k<list.size();k++)if(list.get(k).id()==f.doc()){i=k;break;}
  minecraft.setScreen(new PosterScreen(this,list,i,target,f.category(),f.seconds(),f.brightness(),f.mask(),f.mode()==2,rear,f.fill()));
 }
 private void openDocument(List<Catalog.Doc> docs,int i){
  var f=currentFace();
  if(target==null||f==null)minecraft.setScreen(new PosterScreen(this,docs,i));
  else minecraft.setScreen(new PosterScreen(this,docs,i,target,0,30,f.brightness(),f.mask(),false,rear,f.fill()));
 }
 private int knownCount=-1;
 private int category=0,offset=0,cols,cardWidth,cardHeight,gridX,gridY;
 private String query="";
 private EditBox search;
 private Button cat,previous,next;
 private final List<Button> rows=new ArrayList<>(), tabs=new ArrayList<>();
 private static final int[] COLORS={0x75ded1,0x82c7d7,0x80cc8b,0xb5a0e8,0x82b9ea,0xe4b671,0xe39796,0x92cbd3,0xe4a5a1,0x91c0d0,0xf5cd78};
 public LibraryScreen(){super(Component.literal("PokéLab Database"));}
 @Override protected void init(){
 rows.clear();tabs.clear();cat=null;previous=null;next=null;
 boolean wide=width>=460;
 gridX=wide?118:12;gridY=wide?58:target!=null?106:82;
 int area=width-gridX-12;cols=area>=520?3:area>=280?2:1;
 cardWidth=(area-(cols-1)*6)/cols;
 cardHeight=height>=300?76:49;
 if(target!=null){
  addRenderableWidget(Button.builder(Component.literal("Paramètres"),b->openSettings()).bounds(wide?8:12,wide?30:54,wide?104:96,20).build());
  addRenderableWidget(Button.builder(Component.literal("Document actuel"),b->openCurrent()).bounds(wide?8:114,wide?height-25:54,wide?104:Math.min(116,width-126),20).build());
 }
 addRenderableWidget(Button.builder(Component.literal("+ Importer URL"),b->minecraft.setScreen(new ImportScreen(this))).bounds(wide?8:12,wide?height-48:target!=null?78:54,wide?104:Math.min(140,width-24),20).build());
 if(wide){
  for(int i=0;i<Catalog.CATEGORIES.size();i++){final int c=i;int th=Math.min(20,Math.max(12,(height-106)/Catalog.CATEGORIES.size()));tabs.add(addRenderableWidget(Button.builder(Component.literal(Catalog.CATEGORIES.get(i)),b->{category=c;offset=0;refresh();}).bounds(8,55+i*th,104,th-1).build()));}
 }else{cat=addRenderableWidget(Button.builder(Component.literal(""),b->{category=(category+1)%Catalog.CATEGORIES.size();offset=0;refresh();}).bounds(12,30,96,20).build());}
 int sx=wide?gridX:114;
 search=new EditBox(font,sx,30,width-sx-12,20,Component.literal("Rechercher"));search.setMaxLength(80);search.setValue(query);search.setHint(Component.literal("Rechercher : IV, baies, EV..."));search.setResponder(s->{query=s;offset=0;refresh();});addRenderableWidget(search);
 int count=Math.max(1,(height-gridY-32)/(cardHeight+5))*cols;
 for(int i=0;i<count;i++){final int k=i;rows.add(addRenderableWidget(Button.builder(Component.empty(),b->{List<Catalog.Doc> d=filtered();if(offset+k<d.size())openDocument(d,offset+k);}).bounds(gridX+(i%cols)*(cardWidth+6),gridY+(i/cols)*(cardHeight+5),cardWidth,cardHeight).build()));}
 previous=addRenderableWidget(Button.builder(Component.literal("<"),b->{offset=Math.max(0,offset-rows.size());refresh();}).bounds(gridX,height-25,30,19).build());
 next=addRenderableWidget(Button.builder(Component.literal(">"),b->{offset+=rows.size();refresh();}).bounds(width-42,height-25,30,19).build());refresh();
 }
 private static String norm(String s){return Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT);}
 private List<Catalog.Doc> filtered(){String c=Catalog.CATEGORIES.get(category);String q=norm(query);return Catalog.docs().stream().filter(d->category==0||(c.equals("Favoris")?ClientPreferences.favorites().contains(d.id()):d.category().equals(c))).filter(d->norm(d.title()+" "+d.category()+" "+d.id()).contains(q)).toList();}
 private void refresh(){if(previous==null||rows.isEmpty())return;List<Catalog.Doc> docs=filtered();offset=Math.min(offset,Math.max(0,((docs.size()-1)/rows.size())*rows.size()));if(cat!=null)cat.setMessage(Component.literal(Catalog.CATEGORIES.get(category)));for(int i=0;i<tabs.size();i++)tabs.get(i).active=i!=category;for(int i=0;i<rows.size();i++){Button b=rows.get(i);b.visible=offset+i<docs.size();if(b.visible)b.setMessage(Component.empty());}previous.active=offset>0;next.active=offset+rows.size()<docs.size();}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){
 g.fill(0,0,width,height,0xFF0D1720);g.fill(0,0,width,26,0xFF172B38);g.fill(0,25,width,26,0xFF397E85);
 g.drawString(font,target==null?"POKÉLAB // DATABASE":rear?"POKÉLAB // FACE ARRIÈRE":"POKÉLAB // FACE AVANT",12,9,0x75DED1);if(width>=400)g.drawString(font,"ARCHIVES SCIENTIFIQUES",width-145,9,0x90AEBB);
 if(!tabs.isEmpty()){g.fill(4,52,115,height-31,0xFF132630);}
 super.render(g,mx,my,dt);
 List<Catalog.Doc> docs=filtered();
 for(int i=0;i<rows.size()&&offset+i<docs.size();i++){
  Button b=rows.get(i);Catalog.Doc d=docs.get(offset+i);int x=b.getX(),y=b.getY(),w=b.getWidth(),h=b.getHeight();boolean hover=b.isHoveredOrFocused();
  int color=COLORS[Math.max(0,Catalog.CATEGORIES.indexOf(d.category()))];
  g.fill(x+1,y+1,x+w-1,y+h-1,hover?0xFF254453:0xFF172C39);g.fill(x+1,y+1,x+3,y+h-1,0xFF000000|color);
  int iw=Math.max(1,Math.min(78,Math.min(w/3,(int)((h-10)*d.ratio())))),ih=Math.max(1,(int)(iw/d.ratio())),ix=x+7,iy=y+(h-ih)/2;
  g.blit(d.texture(),ix,iy,iw,ih,0f,0f,d.thumbWidth(),d.thumbHeight(),d.thumbWidth(),d.thumbHeight());
  int tx=ix+iw+6, tw=Math.max(10,x+w-tx-5);
  g.drawString(font,font.plainSubstrByWidth(String.format(Locale.ROOT,"%02d  %s",d.id(),d.category().toUpperCase(Locale.ROOT)),tw),tx,y+6,color);
  String title=d.title();String first=font.plainSubstrByWidth(title,tw);int cut=first.length();if(cut<title.length()&&first.lastIndexOf(' ')>0)cut=first.lastIndexOf(' ');
  g.drawString(font,title.substring(0,cut),tx,y+19,0xECF5F7);if(cut<title.length())g.drawString(font,font.plainSubstrByWidth(title.substring(cut).trim(),tw),tx,y+30,0xECF5F7);
  if(ClientPreferences.favorites().contains(d.id()))g.drawString(font,"*",x+w-11,y+h-11,0xF5CD78);
 }
 if(docs.isEmpty())g.drawCenteredString(font,"Aucun document",gridX+(width-gridX)/2,height/2,0xA9BCC6);
 g.drawCenteredString(font,(docs.isEmpty()?0:offset+1)+"-"+Math.min(offset+rows.size(),docs.size())+" / "+docs.size(),gridX+(width-gridX-12)/2,height-19,0xA8CFD5);
 }
 @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){if(y>=gridY&&y<height-27&&x>=gridX&&vertical!=0){if(vertical<0&&next.active)offset+=rows.size();else if(vertical>0&&previous.active)offset=Math.max(0,offset-rows.size());refresh();return true;}return super.mouseScrolled(x,y,horizontal,vertical);}
 @Override public void tick(){super.tick();int count=Catalog.docs().size();if(count!=knownCount){knownCount=count;refresh();}}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}
