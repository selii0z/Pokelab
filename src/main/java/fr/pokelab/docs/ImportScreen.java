package fr.pokelab.docs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
public final class ImportScreen extends Screen{
 private final LibraryScreen parent;
 private EditBox name,url;
 public ImportScreen(LibraryScreen parent){super(Component.literal("Importer une image"));this.parent=parent;}
 @Override protected void init(){
 int w=Math.min(420,width-24),x=(width-w)/2,y=height/2-53;
 name=new EditBox(font,x,y,w,20,Component.literal("Nom"));name.setMaxLength(60);name.setHint(Component.literal("Nom du document"));addRenderableWidget(name);
 url=new EditBox(font,x,y+34,w,20,Component.literal("URL"));url.setMaxLength(1024);url.setHint(Component.literal("https://raw.githubusercontent.com/.../image.png"));addRenderableWidget(url);
 addRenderableWidget(Button.builder(Component.literal("Annuler"),b->onClose()).bounds(x,y+76,w/2-2,20).build());
 addRenderableWidget(Button.builder(Component.literal("Importer"),b->{if(!name.getValue().isBlank()&&!url.getValue().isBlank()){PacketDistributor.sendToServer(new PersonalPacket.Import(name.getValue().trim(),url.getValue().trim()));onClose();}}).bounds(x+w/2+2,y+76,w-w/2-2,20).build());
 }
 @Override public void render(GuiGraphics g,int mx,int my,float dt){g.fill(0,0,width,height,0xFF0D1720);g.drawCenteredString(font,"POKÉLAB // IMPORT URL",width/2,12,0x75DED1);int y=height/2-53;g.drawCenteredString(font,"Nom du document",width/2,y-11,0xD6E4E8);g.drawCenteredString(font,"Lien HTTPS direct PNG / JPG",width/2,y+23,0xD6E4E8);g.drawCenteredString(font,font.plainSubstrByWidth("GitHub Raw, Imgur, CDN Discord — administrateur",width-16),width/2,y+58,0xA6BFC5);super.render(g,mx,my,dt);}
 @Override public void onClose(){minecraft.setScreen(parent);}
 @Override public void renderBackground(GuiGraphics g,int mx,int my,float dt){}
 @Override public boolean isPauseScreen(){return false;}
}
