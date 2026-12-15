package fr.pokelab.docs;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import java.util.List;
final class TerminalTypography{
 static final ResourceLocation FONT=ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"terminal");
 static Component style(String s){return Component.literal(s).withStyle(v->v.withFont(FONT));}
 static int width(String s){return Minecraft.getInstance().font.width(style(s));}
 static String fit(String s,int max){if(max<=0)return "";if(width(s)<=max)return s;String end="…";while(!s.isEmpty()&&width(s+end)>max)s=s.substring(0,s.offsetByCodePoints(s.length(),-1));return width(s+end)<=max?s+end:"";}
 static List<String> wrap(String s,int max,int count){List<String> lines=new ArrayList<>();String remaining=s.strip();while(!remaining.isEmpty()&&lines.size()<count){if(lines.size()==count-1||width(remaining)<=max){lines.add(fit(remaining,max));break;}int end=remaining.length();while(end>0&&width(remaining.substring(0,end))>max)end=remaining.offsetByCodePoints(end,-1);if(end==0)break;int space=remaining.lastIndexOf(' ',end);if(space>0)end=space;lines.add(remaining.substring(0,end).strip());remaining=remaining.substring(end).strip();}return lines;}
}
