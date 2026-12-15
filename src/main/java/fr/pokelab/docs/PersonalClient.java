package fr.pokelab.docs;
import java.io.ByteArrayInputStream;
import java.util.HashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.ResourceLocation;
final class PersonalClient{
 private record Pending(String title,int w,int h,byte[] bytes,int next){}
 private static final HashMap<Integer,Pending> pending=new HashMap<>();
 static void accept(PersonalPacket.Chunk p){
 Minecraft mc=Minecraft.getInstance();
 if(p.id()==0){pending.clear();for(int i=Catalog.FIRST;i<=Catalog.LAST;i++)mc.getTextureManager().release(ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"personal/"+i));if(mc.getSingleplayerServer()==null)Catalog.clearPersonal();return;}
 if(p.id()<Catalog.FIRST||p.id()>Catalog.LAST||!PersonalPacket.sizeOK(p.width(),p.height())||p.total()<1||p.total()>PersonalPacket.MAX_BYTES||p.offset()<0||p.data().length<1||p.offset()>p.total()-p.data().length)return;
 Pending old=pending.get(p.id());if(p.offset()==0)old=new Pending(p.title(),p.width(),p.height(),new byte[p.total()],0);
 if(old==null||old.next()!=p.offset()||old.bytes().length!=p.total())return;
 System.arraycopy(p.data(),0,old.bytes(),p.offset(),p.data().length);int next=p.offset()+p.data().length;
 if(next<p.total()){pending.put(p.id(),new Pending(old.title(),old.w(),old.h(),old.bytes(),next));return;}
 pending.remove(p.id());
 try{NativeImage img=NativeImage.read(new ByteArrayInputStream(old.bytes()));if(img.getWidth()!=old.w()||img.getHeight()!=old.h()){img.close();return;}
 ResourceLocation loc=ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"personal/"+p.id());mc.getTextureManager().release(loc);mc.getTextureManager().register(loc,new DynamicTexture(img));Catalog.addPersonal(p.id(),old.title(),old.w(),old.h());
 }catch(Exception ex){com.mojang.logging.LogUtils.getLogger().warn("Pokelab personal texture",ex);}
 }
}
