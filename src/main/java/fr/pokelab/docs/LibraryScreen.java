package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.text.Normalizer;
public final class LibraryScreen extends Screen {
 static final Set<Integer> FAVORITES=new HashSet<>();
 private int category=0,offset=0;
 private String query="";
 private EditBox search;
 private Button cat,previous,next;
 private final List<Button> rows=new ArrayList<>();
 public LibraryScreen(){super(Component.literal("PokéLab Database"));}
 @Override protected void init(){
 rows.clear();int x=12;int w=width-24;
 cat=addRenderableWidget(Button.builder(Component.literal(""),b->{category=(category+1)%Catalog.CATEGORIES.size();offset=0;refresh();}).bounds(x,28,Math.min(104,w/3),20).build());
 search=new EditBox(font,x+cat.getWidth()+5,28,w-cat.getWidth()-5,20,Component.literal("Rechercher"));
 search.setMaxLength(80);search.setValue(query);search.setHint(Component.literal("Rechercher un document..."));
 search.setResponder(s->{query=s;offset=0;refresh();});addRenderableWidget(search);
 int count=Math.max(1,(height-90)/23);
 for(int i=0;i<count;i++){final int index=i;rows.add(addRenderableWidget(Button.builder(Component.empty(),b->{List<Catalog.Doc> docs=filtered();int k=offset+index;if(k<docs.size())minecraft.setScreen(new PosterScreen(this,docs,k));}).bounds(x,56+i*23,w,21).build()));}
 previous=addRenderableWidget(Button.builder(Component.literal("<"),b->{offset=Math.max(0,offset-rows.size());refresh();}).bounds(x,height-27,34,20).build());
 next=addRenderableWidget(Button.builder(Component.literal(">"),b->{offset+=rows.size();refresh();}).bounds(width-46,height-27,34,20).build());refresh();
 }
 private static String norm(String s){return Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT);}
 private List<Catalog.Doc> filtered(){String c=Catalog.CATEGORIES.get(category);String q=norm(query);return Catalog.DOCS.stream().filter(d->category==0||(c.equals("Favoris")?FAVORITES.contains(d.id()):d.category().equals(c))).filter(d->norm(d.title()+" "+d.category()+" "+d.id()).contains(q)).toList();}
 private void refresh(){if(cat==null||previous==null||rows.isEmpty())return;List<Catalog.Doc> docs=filtered();offset=Math.min(offset,Math.max(0,((docs.size()-1)/rows.size())*rows.size()));cat.setMessage(Component.literal(Catalog.CATEGORIES.get(category)));for(int i=0;i<rows.size();i++){Button b=rows.get(i);b.visible=offset+i<docs.size();if(b.visible){Catalog.Doc doc=docs.get(offset+i);String text=(FAVORITES.contains(doc.id())?"* ":"")+doc.label();b.setMessage(Component.literal(font.plainSubstrByWidth(text,b.getWidth()-12)));}}previous.active=offset>0;next.active=offset+rows.size()<docs.size();}
 @Override public void render(GuiGraphics g,int mx,int my,float dt){g.fill(0,0,width,height,0xF5101C28);g.drawString(font,"POKÉLAB // BASE DOCUMENTAIRE",12,10,0x63D9CC);g.drawCenteredString(font,filtered().size()+" document(s) / 29",width/2,height-20,0xC4D8E4);super.render(g,mx,my,dt);}
 @Override public boolean isPauseScreen(){return false;}
}
