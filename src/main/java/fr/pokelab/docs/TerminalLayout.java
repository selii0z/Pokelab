package fr.pokelab.docs;
import java.util.*;
import java.text.Normalizer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
/** One layout for the interactive GUI and the physical panel. All coordinates are panel-local. */
final class TerminalLayout{
 static final int BG=0xFF0D1720,HEADER=0xFF172B38,PANEL=0xFF19313F,BORDER=0xFF385763,TEAL=0xFF75DED1,WHITE=0xFFECF5F7,MUTED=0xFFA8CFD5,ORANGE=0xFFFFA64B;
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
  void fill(int x,int y,int w,int h,int color);
  void text(String text,int x,int y,int color,int maxWidth);
  void image(ResourceLocation tex,int tw,int th,int x,int y,int w,int h,float u0,float v0,float u1,float v1,int light);
 }
 record Hit(String action,int value,int x,int y,int w,int h){boolean contains(double px,double py){return px>=x&&px<x+w&&py>=y&&py<y+h;}}
 static int width(int span){return span==2?480:280;}
 static int height(int span){return span==2?320:510;}
 static int pageSize(int span){return span==2?8:7;}
 static String norm(String s){return Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT);}
 static List<Catalog.Doc> filtered(TerminalState s){String cat=Catalog.CATEGORIES.get(s.filter),q=norm(s.query);return Catalog.docs().stream().filter(d->s.filter==0||(cat.equals("Favoris")?(s.favorites&(1L<<(d.id()-1)))!=0:d.category().equals(cat))).filter(d->norm(d.title()+" "+d.category()+" "+d.id()).contains(q)).toList();}
 static int offset(int requested,int count,int size){return Math.max(0,Math.min(requested,Math.max(0,((count-1)/size)*size)));}
 private final Canvas c;private final int w,h;private final View v;private final TerminalState s;private final List<Hit> hits=new ArrayList<>();
 private TerminalLayout(Canvas c,View v,TerminalState s){this.c=c;this.v=v;this.s=s;w=width(v.span());h=height(v.span());}
 static List<Hit> draw(Canvas c,View v,TerminalState s){var l=new TerminalLayout(c,v,s);l.draw();return l.hits;}
 private void btn(String action,int value,String title,int x,int y,int bw,int bh,boolean selected){
  if(bw<=0||bh<=0)return;c.fill(x,y,bw,bh,selected?0xFF25565B:PANEL);c.fill(x,y,bw,1,selected?TEAL:BORDER);c.fill(x,y+bh-1,bw,1,BORDER);c.text(title,x+5,y+Math.max(2,(bh-8)/2),selected?TEAL:WHITE,bw-10);hits.add(new Hit(action,value,x,y,bw,bh));
 }
 private void line(String text,int x,int y,int max){c.text(text,x,y,MUTED,max);}
 private void draw(){
  c.fill(0,0,w,h,BG);
  int page=v.locked()?0:s.page;
  if(page==0){
   drawDoc(v.doc(),0,0,w,h,v.fill(),v.crop(),v.brightness());
   if(v.locked())return;
   if(v.mode()==2){btn("manual",-1,"<",6,h-53,25,20,false);btn("manual",1,">",w-31,h-53,25,20,false);}
   footer(page);return;
  }
  c.fill(0,0,w,25,HEADER);c.fill(0,24,w,1,BORDER);
  c.text("POKÉLAB // "+switch(page){case 1->"BIBLIOTHÈQUE";case 2->"PARAMÈTRES";case 3->"DOCUMENT";default->"PLAYLIST";},8,8,TEAL,w-16);
  switch(page){case 1->library();case 2->settings();case 3->preview();case 4->playlist();default->{}}
  footer(page);
 }
 private void footer(int page){int y=h-28,bw=(w-20)/4;c.fill(0,y,w,28,HEADER);btn("page",0,"Document",4,y+4,bw,20,page==0);btn("page",1,"Bibliothèque",8+bw,y+4,bw,20,page==1);btn("page",2,"Paramètres",12+2*bw,y+4,bw,20,page==2||page==4);btn("lock",0,"Verrouiller",16+3*bw,y+4,bw,20,false);}
 private void drawDoc(int id,int x,int y,int dw,int dh,boolean fill,Crop crop,int brightness){
  c.fill(x,y,dw,dh,0xFF090C10);boolean standby=id==30;Catalog.Doc d=Catalog.find(id);if(d==null&&!standby){c.text("Image indisponible",x+5,y+5,MUTED,dw-10);return;}
  ResourceLocation tex=standby?ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"textures/gui/standby.png"):d.hd();int tw=standby?1800:d.width(),th=standby?1200:d.height();
  var p=DisplayProjection.of((float)dw/dh,(float)tw/th,fill,standby?Crop.NONE:crop);
  int l=x+Math.round(dw*p.left()),t=y+Math.round(dh*p.top()),r=x+Math.round(dw*p.right()),b=y+Math.round(dh*p.bottom());
  c.image(tex,tw,th,l,t,Math.max(1,r-l),Math.max(1,b-t),p.u0(),p.v0(),p.u1(),p.v1(),new int[]{102,179,255}[Math.max(0,Math.min(2,brightness))]);
 }
 private void library(){
  boolean wide=v.span()==2;int x=wide?110:8,area=w-x-8;
  if(wide){for(int i=0;i<Catalog.CATEGORIES.size();i++)btn("filter",i,Catalog.CATEGORIES.get(i),6,31+i*20,98,19,s.filter==i);btn("import",0,"+ Importer URL",6,h-55,98,21,false);}
  else{btn("cycleFilter",0,Catalog.CATEGORIES.get(s.filter)+" >",8,30,158,21,true);btn("import",0,"+ Importer URL",171,30,w-179,21,false);}
  int searchY=wide?30:56;btn("search",0,s.query.isEmpty()?"Rechercher : IV, baies...":s.query,x,searchY,area-26,21,false);btn("clear",0,"X",x+area-22,searchY,22,21,false);
  List<Catalog.Doc> docs=filtered(s);int count=pageSize(v.span()),off=offset(s.offset,docs.size(),count),cols=wide?2:1,rows=count/cols;
  int cy=searchY+27,available=h-56-cy,rowH=Math.max(24,available/rows),cw=(area-5*(cols-1))/cols;
  for(int k=0;k<count&&off+k<docs.size();k++){
   Catalog.Doc d=docs.get(off+k);int bx=x+(k%cols)*(cw+5),by=cy+(k/cols)*rowH,bh=rowH-4;
   c.fill(bx,by,cw,bh,PANEL);c.fill(bx,by,2,bh,TEAL);
   int iw=Math.max(1,Math.min(58,Math.min(cw/3,(int)((bh-8)*d.ratio())))),ih=Math.max(1,(int)(iw/d.ratio()));
   c.image(d.texture(),d.thumbWidth(),d.thumbHeight(),bx+5,by+(bh-ih)/2,iw,ih,0,0,1,1,255);
   int tx=bx+iw+9,tw=cw-iw-15;c.text(String.format(Locale.ROOT,"%02d | %s",d.id(),d.category()),tx,by+5,TEAL,tw);
   c.text(d.title(),tx,by+17,WHITE,tw);if((s.favorites&(1L<<(d.id()-1)))!=0)c.text("*",bx+cw-10,by+3,ORANGE,9);
   hits.add(new Hit("preview",d.id(),bx,by,cw,bh));
  }
  if(docs.isEmpty())line("Aucun document",x+8,cy+10,area-16);
  btn("scroll",-count,"<",x,h-52,26,20,false);btn("scroll",count,">",w-34,h-52,26,20,false);
  line((docs.isEmpty()?0:off+1)+"-"+Math.min(off+count,docs.size())+" / "+docs.size(),x+34,h-46,area-68);
 }
 private void settings(){
  boolean wide=v.span()==2;int x=8,bw=wide?205:w-16,y=31,step=25;
  btn("mode",0,"Mode : "+MODES[s.mode],x,y,bw,21,false);y+=step;
  btn("dept",0,"Département : "+DisplayConfig.categoryName(s.dept),x,y,bw,21,false);y+=step;
  btn("doc",-1,"<",x,y,25,21,false);btn("duration",0,s.mode==1?"Durée : "+s.seconds+" s":"Document "+s.doc,x+29,y,bw-58,21,false);btn("doc",1,">",x+bw-25,y,25,21,false);y+=step;
  btn("brightness",0,"Luminosité : "+new int[]{40,70,100}[s.brightness]+" %",x,y,bw,21,false);y+=step;
  btn("playlist",0,"Playlist : "+Long.bitCount(s.mask&DisplayConfig.availableMask())+" documents",x,y,bw,21,false);y+=step;
  btn("fit",0,s.fill?(s.crop.enabled()&&s.cropDoc==s.doc?"Format : Cadrage personnalisé":"Format : Remplir"):"Format : Ajuster",x,y,bw,21,false);y+=step;
  if(s.mode==0)btn("cropSettings",0,"Modifier le cadrage",x,y,bw,21,false);else line("Cadrage disponible en mode fixe",x+4,y+6,bw-8);y+=step;
  btn("apply",0,"Appliquer",x,y,bw,23,true);
  int px=wide?225:8,py=wide?32:y+30,pw=w-px-8,ph=h-33-py;
  if(ph>20){Catalog.Doc d=Catalog.find(s.doc);c.text(s.mode==3?"Mode veille":d==null?"Document indisponible":d.label(),px,py,TEAL,pw);int by=py+14;drawDoc(s.mode==3?30:s.doc,px,by,pw,Math.max(1,ph-14),s.fill,s.mode==0&&s.cropDoc==s.doc?s.crop:Crop.NONE,s.brightness);}
 }
 private void preview(){
  Catalog.Doc d=Catalog.find(s.preview);if(d==null){line("Document indisponible",8,35,w-16);btn("page",1,"Retour",8,55,w-16,22,false);return;}
  c.text(d.label(),8,32,WHITE,w-16);drawDoc(d.id(),8,46,w-16,h-112,false,Crop.NONE,v.brightness());
  int bw=(w-26)/3;btn("page",1,"Retour",8,h-58,bw,24,false);btn("favorite",d.id(),(s.favorites&(1L<<(d.id()-1)))!=0?"* Favori":"Favori",13+bw,h-58,bw,24,false);btn("cropPreview",d.id(),"Afficher / cadrer",18+2*bw,h-58,bw,24,true);
 }
 private void playlist(){
  int count=v.span()==2?8:16;List<Catalog.Doc> docs=Catalog.docs();int off=offset(s.offset,docs.size(),count);
  btn("all",1,"Tout",8,30,(w-20)/2,21,false);btn("all",0,"Aucun",12+(w-20)/2,30,(w-20)/2,21,false);
  for(int i=0;i<count&&off+i<docs.size();i++){var d=docs.get(off+i);boolean on=(s.mask&(1L<<(d.id()-1)))!=0;btn("toggleDoc",d.id(),(on?"[X] ":"[ ] ")+d.label(),8,56+i*25,w-16,22,on);}
  btn("playlistScroll",-count,"<",8,h-54,26,21,false);btn("playlistScroll",count,">",w-34,h-54,26,21,false);btn("acceptPlaylist",0,"Valider "+Long.bitCount(s.mask&DisplayConfig.availableMask()),40,h-54,w-80,21,true);
 }
}
