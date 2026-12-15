package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public final class PlaylistScreen extends Screen {
 private final DisplaySettings parent;
 private long mask;
 private int page=0,rowsPerPage;
 private Button apply,back,forward;
 private final List<Button> rows=new ArrayList<>();
 public PlaylistScreen(DisplaySettings parent,long mask){super(Component.literal("Playlist documentaire"));this.parent=parent;this.mask=mask;}
 @Override protected void init(){
 rows.clear();
 int w=Math.min(380,width-20),x=(width-w)/2;
 rowsPerPage=Math.max(1,(height-104)/21);
 page=Math.max(0,Math.min(page,(Catalog.docs().size()-1)/rowsPerPage));
 addRenderableWidget(Button.builder(Component.literal("Tout"),b->{mask=DisplayConfig.availableMask();refresh();}).bounds(x,27,w/2-2,20).build());
 addRenderableWidget(Button.builder(Component.literal("Aucun"),b->{mask=0;refresh();}).bounds(x+w/2+2,27,w-w/2-2,20).build());
 for(int i=0;i<rowsPerPage;i++){final int row=i;rows.add(addRenderableWidget(Button.builder(Component.empty(),b->{int index=page*rowsPerPage+row;if(index<Catalog.docs().size()){mask^=1L<<(Catalog.docs().get(index).id()-1);refresh();}}).bounds(x,50+i*21,w,19).build()));}
 back=addRenderableWidget(Button.builder(Component.literal("<"),b->{page--;refresh();}).bounds(x,height-47,32,19).build());
 forward=addRenderableWidget(Button.builder(Component.literal(">"),b->{page++;refresh();}).bounds(x+w-32,height-47,32,19).build());
 addRenderableWidget(Button.builder(Component.literal("Annuler"),b->onClose()).bounds(x,height-25,w/2-2,20).build());
 apply=addRenderableWidget(Button.builder(Component.literal("Valider"),b->{parent.acceptPlaylist(mask);minecraft.setScreen(parent);}).bounds(x+w/2+2,height-25,w-w/2-2,20).build());
 refresh();
 }
 private void refresh(){
 int start=page*rowsPerPage;
 for(int i=0;i<rows.size();i++){Button b=rows.get(i);int k=start+i;b.visible=k<Catalog.docs().size();if(b.visible){Catalog.Doc d=Catalog.docs().get(k);boolean enabled=(mask&(1L<<(d.id()-1)))!=0;String label=(enabled?"[X] ":"[ ] ")+d.label();b.setMessage(Component.literal(font.plainSubstrByWidth(label,b.getWidth()-12)).withColor(enabled?0xA6E5B6:0xA0AAB1));}}
 back.active=page>0;forward.active=start+rowsPerPage<Catalog.docs().size();apply.active=DisplayConfig.validMask(mask)&&(mask&DisplayConfig.availableMask())!=0;
 }
 @Override public void render(GuiGraphics g,int mx,int my,float dt){g.fill(0,0,width,height,0xFF0D1720);g.drawCenteredString(font,"PLAYLIST // "+Long.bitCount(mask&DisplayConfig.availableMask())+" DOCUMENT(S)",width/2,10,0x75DED1);g.drawCenteredString(font,(page+1)+" / "+((Catalog.docs().size()-1)/rowsPerPage+1),width/2,height-41,0xA8CFD5);super.render(g,mx,my,dt);}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}
