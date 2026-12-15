package fr.pokelab.docs;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import com.mojang.logging.LogUtils;
final class ClientPreferences {
 private static final Set<Integer> FAVORITES=new TreeSet<>();
 private static boolean loaded=false;
 private static Path file(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config/pokelabdocs-favorites.txt");}
 static Set<Integer> favorites(){load();return FAVORITES;}
 static void toggle(int id){load();if(!FAVORITES.add(id))FAVORITES.remove(id);save();}
 private static void load(){if(loaded)return;loaded=true;try{if(Files.isRegularFile(file()))for(String line:Files.readAllLines(file()))try{int n=Integer.parseInt(line.trim());if(n>=1&&n<=Catalog.DOCS.size())FAVORITES.add(n);}catch(NumberFormatException ignored){}}
 catch(java.io.IOException e){LogUtils.getLogger().warn("Pokelab favorites read failed",e);}}
 private static void save(){try{Path p=file();Files.createDirectories(p.getParent());Path temp=Files.createTempFile(p.getParent(),"pokelabdocs-",".tmp");try{Files.write(temp,FAVORITES.stream().map(String::valueOf).toList());try{Files.move(temp,p,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(temp,p,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(temp);}}catch(java.io.IOException e){LogUtils.getLogger().warn("Pokelab favorites write failed",e);}}
}
