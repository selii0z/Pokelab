package fr.pokelab.docs;
import java.util.*;
import java.text.Normalizer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
/** One layout for the interactive GUI and the physical panel. All coordinates are panel-local. */
final class TerminalLayout{
 static final int BG=0xFF0B1722,HEADER=0xFF122536,PANEL=0xFF1A3041,BORDER=0xFF304B5B,TEAL=0xFF79E0D1,WHITE=0xFFF2F7FA,MUTED=0xFFA2BAC9,ORANGE=0xFFFFBD80;
 static final String[] MODES={"Fixe","Diaporama","Manuel","Veille"};
 record View(int span,int doc,int mode,int dept,int seconds,int brightness,long mask,boolean fill,Crop crop,boolean locked,boolean rear){
  static View of(DisplayConfig cfg,boolean rear){
   BlockState s=cfg.getBlockState();int span=((DisplayBlock)s.getBlock()).span();
   if(rear){var f=cfg.rear();return new View(span,f.visibleDoc(),f.mode(),f.category(),f.seconds(),f.brightness(),f.mask(),f.fill(),f.mode()==0?cfg.crop(true):Crop.NONE,cfg.locked(true),true);}
   int id=s.getValue(DisplayBlock.DOC),mode=id==30?3:s.getValue(DisplayBlock.AUTO)?1:cfg.mode();
   return new View(span,id,mode,cfg.category(),cfg.seconds(),s.getValue(DisplayBlock.BRIGHTNESS),cfg.mask(),cfg.frontFill(),mode==0?cfg.crop(false):Crop.NONE,cfg.locked(false),false);
  }
 }
 interface Canvas{
  default boolean hovered(int x,int y,int w,int h){return false;}
  void fill(int x,int y,int w,int h,int color);
  void text(String text,int x,int y,int color,int maxWidth);
  void image(ResourceLocation tex,int tw,int th,int x,int y,int w,int h,float u0,float v0,float u1,float v1,int light);
 }
 record Hit(String action,int value,int x,int y,int w,int h){boolean contains(double px,double py){return px>=x&&px<x+w&&py>=y&&py<y+h;}}
 static int width(int span){return switch(span){case 1->280;case 5->640;default->480;};}
 static int height(int span){return switch(span){case 1->510;case 4,6->480;default->320;};}
 static int pageSize(int span){return span==1?7:8;}
 static String norm(String s){return Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT);}
 static List<Catalog.Doc> filtered(TerminalState s){String cat=Catalog.CATEGORIES.get(s.filter),q=norm(s.query);return Catalog.docs().stream().filter(d->s.filter==0||(cat.equals("Favoris")?(s.favorites&(1L<<(d.id()-1)))!=0:d.category().equals(cat))).filter(d->norm(d.title()+" "+d.category()+" "+d.id()).contains(q)).toList();}
 static int offset(int requested,int count,int size){return Math.max(0,Math.min(requested,Math.max(0,((count-1)/size)*size)));}
 private final Canvas c;private final int w,h;private final View v;private final TerminalState s;private final List<Hit> hits=new ArrayList<>();
 private TerminalLayout(Canvas c,View v,TerminalState s){this.c=c;this.v=v;this.s=s;w=width(v.span());h=height(v.span());}
 static List<Hit> draw(Canvas c,View v,TerminalState s){var l=new TerminalLayout(c,v,s);l.draw();return l.hits;}
 private void round(int x,int y,int bw,int bh,int color){
  if(bw<5||bh<5){c.fill(x,y,bw,bh,color);return;}c.fill(x+2,y,bw-4,bh,color);c.fill(x,y+2,2,bh-4,color);c.fill(x+bw-2,y+2,2,bh-4,color);
  c.fill(x+1,y+1,1,1,color);c.fill(x+bw-2,y+1,1,1,color);c.fill(x+1,y+bh-2,1,1,color);c.fill(x+bw-2,y+bh-2,1,1,color);
 }
 private void btn(String action,int value,String title,int x,int y,int bw,int bh,boolean selected){
  if(bw<=0||bh<=0)return;
  boolean hover=c.hovered(x,y,bw,bh),primary=action.equals("apply")||action.equals("cropPreview")||action.equals("acceptPlaylist");
  int color=primary?0xFF1C635F:selected?0xFF24524F:hover?0xFF29485C:PANEL;
  round(x,y,bw,bh,selected||primary?0xFF429C93:BORDER);round(x+1,y+1,bw-2,bh-2,color);
  String label=TerminalTypography.fit(title,bw-8);
  c.text(label,x+Math.max(4,(bw-TerminalTypography.width(label))/2),y+Math.max(2,(bh-10)/2),selected?TEAL:WHITE,bw-8);
  if(selected)c.fill(x+4,y+bh-2,bw-8,1,TEAL);
  hits.add(new Hit(action,value,x,y,bw,bh));
 }
 private void line(String text,int x,int y,int max){c.text(text,x,y,MUTED,max);}
 private void draw(){
  c.fill(0,0,w,h,BG);
  int page=v.locked()?0:s.page;
  if(page==0){
   drawDoc(v.doc(),0,0,w,h,v.fill(),v.crop(),v.brightness());
   if(v.locked())return;
   if(v.mode()==2){btn("manual",-1,"‹",6,h-53,25,20,false);btn("manual",1,"›",w-31,h-53,25,20,false);}
   footer(page);return;
  }
  c.fill(0,0,w,25,HEADER);c.fill(0,24,w,1,BORDER);
  c.text("POKÉLAB",8,7,TEAL,75);
  c.text(switch(page){case 1->"Bibliothèque";case 2->"Paramètres";case 3->"Aperçu du document";case 4->"Playlist";case 5->"Catégories";default->"Départements";},89,7,WHITE,w-97);
  switch(page){case 1->library();case 2->settings();case 3->preview();case 4->playlist();case 5->choose(false);case 6->choose(true);default->{}}
  footer(page);
 }
 private void footer(int page){int y=h-28,bw=(w-20)/3;c.fill(0,y,w,28,HEADER);btn("page",0,"Document",5,y+4,bw,20,page==0);btn("page",1,"Bibliothèque",10+bw,y+4,bw,20,page==1||page==5||page==3);btn("page",2,"Réglages",15+2*bw,y+4,bw,20,page==2||page==4||page==6);}
 private void choose(boolean department){
  int count=department?DisplayConfig.CUSTOM+1:Catalog.CATEGORIES.size(),cols=v.span()!=1?2:1,bw=(w-16-(cols-1)*6)/cols;
  line(department?"Choisir un département":"Choisir une catégorie",8,33,w-16);
  for(int i=0;i<count;i++){String name=department?DisplayConfig.categoryName(i):Catalog.CATEGORIES.get(i);if(department&&DisplayConfig.documents(i,s.mask).isEmpty())continue;btn(department?"chooseDept":"chooseFilter",i,name,8+(i%cols)*(bw+6),50+(i/cols)*29,bw,25,i==(department?s.dept:s.filter));}
  btn("page",department?2:1,"Retour",8,h-56,w-16,22,false);
 }
 private void drawDoc(int id,int x,int y,int dw,int dh,boolean fill,Crop crop,int brightness){
  c.fill(x,y,dw,dh,0xFF090C10);boolean standby=id==30;Catalog.Doc d=Catalog.find(id);if(d==null&&!standby){c.text("Image indisponible",x+5,y+5,MUTED,dw-10);return;}
  ResourceLocation tex=standby?ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"textures/gui/standby.png"):d.hd();int tw=standby?1800:d.width(),th=standby?1200:d.height();
  var p=DisplayProjection.of((float)dw/dh,(float)tw/th,fill,standby?Crop.NONE:crop);if(p.right()<=p.left()||p.bottom()<=p.top())return;
  int l=x+Math.round(dw*p.left()),t=y+Math.round(dh*p.top()),r=x+Math.round(dw*p.right()),b=y+Math.round(dh*p.bottom());
  c.image(tex,tw,th,l,t,Math.max(1,r-l),Math.max(1,b-t),p.u0(),p.v0(),p.u1(),p.v1(),new int[]{102,179,255}[Math.max(0,Math.min(2,brightness))]);
 }
 private void library(){
  boolean wide=v.span()!=1;int x=wide?110:8,area=w-x-8;
  if(wide){for(int i=0;i<Catalog.CATEGORIES.size();i++)btn("filter",i,Catalog.CATEGORIES.get(i),6,31+i*20,98,19,s.filter==i);btn("import",0,"+ Importer URL",6,h-55,98,21,false);}
  else{btn("cycleFilter",0,"Catégorie : "+Catalog.CATEGORIES.get(s.filter)+"  ›",8,30,158,21,true);btn("import",0,"+ Importer URL",171,30,w-179,21,false);}
  int searchY=wide?30:56;btn("search",0,s.query.isEmpty()?"Rechercher : IV, baies...":s.query,x,searchY,area-26,21,false);btn("clear",0,"X",x+area-22,searchY,22,21,false);
  List<Catalog.Doc> docs=filtered(s);int count=pageSize(v.span()),off=offset(s.offset,docs.size(),count),cols=wide?2:1,rows=count/cols;
  int cy=searchY+27,available=h-56-cy,rowH=Math.max(24,available/rows),cw=(area-5*(cols-1))/cols;
  for(int k=0;k<count&&off+k<docs.size();k++){
   Catalog.Doc d=docs.get(off+k);int bx=x+(k%cols)*(cw+5),by=cy+(k/cols)*rowH,bh=rowH-4;
   round(bx,by,cw,bh,c.hovered(bx,by,cw,bh)?0xFF315565:BORDER);round(bx+1,by+1,cw-2,bh-2,c.hovered(bx,by,cw,bh)?0xFF27495B:PANEL);c.fill(bx+1,by+4,2,bh-8,TEAL);
   int iw=Math.max(1,Math.min(58,Math.min(cw/3,(int)((bh-8)*d.ratio())))),ih=Math.max(1,(int)(iw/d.ratio()));
   c.image(d.texture(),d.thumbWidth(),d.thumbHeight(),bx+5,by+(bh-ih)/2,iw,ih,0,0,1,1,255);
   int tx=bx+iw+9,tw=cw-iw-15;c.text(String.format(Locale.ROOT,"%02d | %s",d.id(),d.category()),tx,by+5,TEAL,tw);
   var lines=TerminalTypography.wrap(d.title(),tw-3,2);for(int li=0;li<lines.size();li++)c.text(lines.get(li),tx,by+17+li*11,WHITE,tw-3);if((s.favorites&(1L<<(d.id()-1)))!=0)c.text("*",bx+cw-10,by+3,ORANGE,9);
   hits.add(new Hit("preview",d.id(),bx,by,cw,bh));
  }
  if(docs.isEmpty())line("Aucun document",x+8,cy+10,area-16);
  btn("scroll",-count,"<",x,h-52,26,20,false);btn("scroll",count,">",w-34,h-52,26,20,false);
  line((docs.isEmpty()?0:off+1)+"-"+Math.min(off+count,docs.size())+" / "+docs.size(),x+34,h-46,area-68);
 }
 private void settings(){
  boolean wide=v.span()!=1;int x=8,bw=wide?230:w-16,y=31;
  line("Mode d’affichage",x,y,bw);y+=12;
  int mw=(bw-4)/2;
  for(int i=0;i<4;i++)btn("setMode",i,MODES[i],x+(i%2)*(mw+4),y+(i/2)*22,mw,20,s.mode==i);y+=48;
  btn("deptMenu",0,DisplayConfig.categoryName(s.dept)+"  ›",x,y,bw,20,false);y+=24;
  btn("doc",-1,"‹",x,y,25,20,false);btn("duration",0,s.mode==1?"Durée : "+s.seconds+" s  ›":"Document "+s.doc,x+29,y,bw-58,20,false);btn("doc",1,"›",x+bw-25,y,25,20,false);y+=25;
  line("Luminosité",x,y,bw);y+=11;int lightW=(bw-8)/3;for(int i=0;i<3;i++)btn("setBrightness",i,new int[]{40,70,100}[i]+" %",x+i*(lightW+4),y,lightW,20,s.brightness==i);y+=25;
  line("Format de l’image",x,y,bw);y+=11;
  btn("setFit",0,"Image entière",x,y,mw,20,!s.fill);btn("setFit",1,"Remplir",x+mw+4,y,mw,20,s.fill);y+=24;
  if(wide){
   int px=250,py=32,pw=w-px-8,ph=146;Catalog.Doc d=Catalog.find(s.doc);
   c.text(s.mode==3?"Mode veille":d==null?"Document indisponible":d.label(),px,py,TEAL,pw);
   drawDoc(s.mode==3?30:s.doc,px,py+13,pw,ph,s.fill,s.mode==0&&s.cropDoc==s.doc?s.crop:Crop.NONE,s.brightness);
   btn("playlist",0,"Playlist · "+Long.bitCount(s.mask&DisplayConfig.availableMask())+" documents",px,199,pw,21,false);
   if(s.mode==0)btn("cropSettings",0,"Cadrage / dimensions",px,224,pw,21,false);
   btn("apply",0,"Appliquer",px,251,pw,29,true);
   if(v.span()==6)btn("orientation",0,"Orientation du support  ›",px,289,pw,26,false);
  }else{
   btn("playlist",0,"Playlist · "+Long.bitCount(s.mask&DisplayConfig.availableMask())+" documents",x,y,bw,23,false);y+=27;
   if(s.mode==0){btn("cropSettings",0,"Cadrage / dimensions",x,y,bw,23,false);y+=27;}
   btn("apply",0,"Appliquer",x,y,bw,26,true);y+=31;
   int ph=h-35-y;if(ph>20)drawDoc(s.mode==3?30:s.doc,x,y,bw,ph,s.fill,s.mode==0&&s.cropDoc==s.doc?s.crop:Crop.NONE,s.brightness);
  }
 }
 private void preview(){
  Catalog.Doc d=Catalog.find(s.preview);if(d==null){line("Document indisponible",8,35,w-16);btn("page",1,"Retour",8,55,w-16,22,false);return;}
  c.text(d.label(),8,32,WHITE,w-16);drawDoc(d.id(),8,46,w-16,h-112,false,Crop.NONE,v.brightness());
  int bw=(w-26)/4;btn("page",1,"Retour",8,h-58,bw,24,false);btn("favorite",d.id(),(s.favorites&(1L<<(d.id()-1)))!=0?"* Favori":"Favori",13+bw,h-58,bw,24,false);btn("cropPreview",d.id(),"Afficher / cadrer",18+2*bw,h-58,w-26-2*bw,24,true);
 }
 private void playlist(){
  int count=v.span()!=1?8:16;List<Catalog.Doc> docs=Catalog.docs();int off=offset(s.offset,docs.size(),count);
  btn("all",1,"Tout",8,30,(w-20)/2,21,false);btn("all",0,"Aucun",12+(w-20)/2,30,(w-20)/2,21,false);
  for(int i=0;i<count&&off+i<docs.size();i++){var d=docs.get(off+i);boolean on=(s.mask&(1L<<(d.id()-1)))!=0;btn("toggleDoc",d.id(),(on?"[X] ":"[ ] ")+d.label(),8,56+i*25,w-16,22,on);}
  btn("playlistScroll",-count,"<",8,h-54,26,21,false);btn("playlistScroll",count,">",w-34,h-54,26,21,false);btn("acceptPlaylist",0,"Valider "+Long.bitCount(s.mask&DisplayConfig.availableMask()),40,h-54,w-80,21,true);
 }
}
