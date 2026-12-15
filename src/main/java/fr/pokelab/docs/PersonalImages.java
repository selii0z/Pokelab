package fr.pokelab.docs;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URI;
import javax.net.ssl.HttpsURLConnection;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@EventBusSubscriber(modid=DatabaseMod.ID)
public final class PersonalImages{
 private record Image(String title,int width,int height,byte[] bytes){}
 private static final Map<Integer,Image> images=new TreeMap<>();
 private static final Set<String> HOSTS=Set.of("raw.githubusercontent.com","i.imgur.com","cdn.discordapp.com","media.discordapp.net");
 private static MinecraftServer active;
 private static boolean busy;
 private static Path folder(MinecraftServer s){return s.getWorldPath(LevelResource.ROOT).resolve("pokelabdocs").resolve("images");}
 @SubscribeEvent public static void started(ServerStartedEvent e){
  active=e.getServer();busy=false;images.clear();Catalog.clearPersonal();
  for(int id=Catalog.FIRST;id<=Catalog.LAST;id++){try{
   Path f=folder(active),png=f.resolve(id+".png"),name=f.resolve(id+".txt");
   if(!Files.isRegularFile(png)||!Files.isRegularFile(name)||Files.size(png)>PersonalPacket.MAX_BYTES||Files.size(name)>512)continue;
   byte[] bytes=Files.readAllBytes(png);String title=Files.readString(name).strip();if(title.isEmpty()||title.length()>60)continue;
   BufferedImage b=decode(bytes);Image im=new Image(title,b.getWidth(),b.getHeight(),bytes);images.put(id,im);Catalog.addPersonal(id,title,im.width(),im.height());
  }catch(Exception ex){com.mojang.logging.LogUtils.getLogger().warn("Pokelab image load failed: "+id,ex);}}
 }
 @SubscribeEvent public static void stopped(ServerStoppedEvent e){if(active==e.getServer()){active=null;images.clear();Catalog.clearPersonal();busy=false;}}
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p){PacketDistributor.sendToPlayer(p,new PersonalPacket.Chunk(0,"",0,0,0,0,new byte[0]));for(var entry:images.entrySet())send(p,entry.getKey(),entry.getValue());}}
 private static void send(ServerPlayer p,int id,Image im){for(int off=0;off<im.bytes().length;off+=PersonalPacket.CHUNK){int end=Math.min(off+PersonalPacket.CHUNK,im.bytes().length);PacketDistributor.sendToPlayer(p,new PersonalPacket.Chunk(id,im.title(),im.width(),im.height(),im.bytes().length,off,Arrays.copyOfRange(im.bytes(),off,end)));}}
 private static void msg(ServerPlayer p,String s){p.sendSystemMessage(Component.literal("PokéLab : "+s));}
 public static void request(PersonalPacket.Import packet,IPayloadContext context){context.enqueueWork(()->{
 if(!(context.player() instanceof ServerPlayer p))return;
 if(!p.hasPermissions(2)){msg(p,"import réservé aux administrateurs.");return;}
 MinecraftServer server=p.server;if(server!=active||busy){msg(p,"un import est déjà en cours ou le serveur n’est pas prêt.");return;}
 int free=0;for(int i=Catalog.FIRST;i<=Catalog.LAST;i++)if(!images.containsKey(i)){free=i;break;}
 if(free==0){msg(p,"les 8 emplacements sont occupés.");return;}
 final int id=free;String title=packet.title().strip();if(title.isEmpty()||title.length()>60||title.codePoints().anyMatch(Character::isISOControl)){msg(p,"nom invalide.");return;}
 final URI uri;try{uri=URI.create(packet.url());if(!allowed(uri))throw new IllegalArgumentException();}catch(Exception ex){msg(p,"URL HTTPS directe non autorisée (GitHub Raw, Imgur, CDN Discord).");return;}
 busy=true;msg(p,"import de "+title+" en cours.");
 Thread worker=new Thread(()->{
  Image result=null;String error=null;try{result=download(uri,title);}catch(Exception ex){error=ex.getMessage();if(error==null)error="image invalide";}
  final Image image=result;final String failure=error;
  server.execute(()->{if(active!=server)return;try{
   if(image==null){msg(p,"import refusé : "+failure);return;}
   Path dir=folder(server);Files.createDirectories(dir);Path tmp=Files.createTempFile(dir,"image-",".tmp");
   try{Files.write(tmp,image.bytes());Files.move(tmp,dir.resolve(id+".png"),StandardCopyOption.REPLACE_EXISTING);Files.writeString(dir.resolve(id+".txt"),title);}finally{Files.deleteIfExists(tmp);}
   images.put(id,image);Catalog.addPersonal(id,title,image.width(),image.height());
   for(ServerPlayer other:server.getPlayerList().getPlayers())send(other,id,image);
   msg(p,"image importée : "+title+" — onglet Personnalisé.");
  }catch(Exception ex){msg(p,"échec de sauvegarde de l’image.");com.mojang.logging.LogUtils.getLogger().warn("Pokelab import",ex);}finally{busy=false;}});
 }, "Pokelab-image-import");worker.setDaemon(true);worker.start();
 });}
 static boolean allowed(URI u){return "https".equalsIgnoreCase(u.getScheme())&&u.getHost()!=null&&HOSTS.contains(u.getHost().toLowerCase(Locale.ROOT))&&u.getUserInfo()==null&&(u.getPort()==-1||u.getPort()==443)&&u.getFragment()==null;}
 private static Image download(URI uri,String title)throws Exception{
 HttpsURLConnection c=(HttpsURLConnection)uri.toURL().openConnection(java.net.Proxy.NO_PROXY);c.setInstanceFollowRedirects(false);c.setConnectTimeout(8000);c.setReadTimeout(8000);c.setRequestProperty("User-Agent","PokelabDatabase/0.3.8");c.setRequestProperty("Accept","image/png,image/jpeg");
 byte[] data;try{
 if(c.getResponseCode()!=200)throw new IOException("lien direct inaccessible (HTTP "+c.getResponseCode()+")");
 if(c.getContentLengthLong()>8L*1024*1024)throw new IOException("fichier source supérieur à 8 Mio");
 try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[16384];int n;long deadline=System.nanoTime()+20_000_000_000L;while((n=in.read(buf))!=-1){if(System.nanoTime()>deadline||out.size()+n>8*1024*1024)throw new IOException("délai ou taille limite dépassé");out.write(buf,0,n);}data=out.toByteArray();}
 }finally{c.disconnect();}
 BufferedImage source=decode(data);
 BufferedImage rgb=new BufferedImage(source.getWidth(),source.getHeight(),BufferedImage.TYPE_INT_RGB);
 var g=rgb.createGraphics();g.setColor(new java.awt.Color(13,23,32));g.fillRect(0,0,rgb.getWidth(),rgb.getHeight());g.drawImage(source,0,0,null);g.dispose();
 ByteArrayOutputStream out=new ByteArrayOutputStream();ImageIO.write(rgb,"png",out);
 if(out.size()>PersonalPacket.MAX_BYTES)throw new IOException("PNG normalisé supérieur à 4 Mio : réduire la taille de l’image");
 return new Image(title,rgb.getWidth(),rgb.getHeight(),out.toByteArray());
 }
 private static BufferedImage decode(byte[] bytes)throws IOException{
 try(ImageInputStream in=ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))){
 if(in==null)throw new IOException("format invalide");var readers=ImageIO.getImageReaders(in);if(!readers.hasNext())throw new IOException("format PNG/JPG requis");
 ImageReader r=readers.next();try{String format=r.getFormatName();if(!format.equalsIgnoreCase("png")&&!format.equalsIgnoreCase("jpeg"))throw new IOException("format PNG/JPG requis");r.setInput(in,true,true);if(!PersonalPacket.sizeOK(r.getWidth(0),r.getHeight(0)))throw new IOException("résolution maximale 4096 px et 12 mégapixels");return r.read(0);}finally{r.dispose();}
 }
 }
}
