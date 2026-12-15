package fr.pokelab.docs;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
/** Draws exactly the same terminal layout on the physical panel, with bounded depth ordering. */
final class WorldTerminalCanvas implements TerminalLayout.Canvas{
 private static final ResourceLocation WHITE=ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"textures/gui/terminal_white.png");
 private final PoseStack.Pose pose;private final MultiBufferSource buffers;private final float x0,y0,z0,sx,sy,normal;private int layer;
 private final Font font=Minecraft.getInstance().font;
 WorldTerminalCanvas(PoseStack.Pose pose,MultiBufferSource buffers,float left,float right,float bottom,float top,float z,boolean rear,int span){
  this.pose=pose;this.buffers=buffers;x0=rear?left:right;y0=top;z0=z;normal=rear?1:-1;sx=(rear?1:-1)*(right-left)/TerminalLayout.width(span);sy=-(top-bottom)/TerminalLayout.height(span);
 }
 private float z(){return z0+normal*(++layer)*0.000035f;}
 public void fill(int x,int y,int w,int h,int color){if(w<=0||h<=0)return;quad(WHITE,x,y,w,h,0,0,1,1,color);}
 public void text(String text,int x,int y,int color,int max){if(max<=0)return;var m=new org.joml.Matrix4f(pose.pose()).translate(x0+x*sx,y0+y*sy,z()).scale(sx,sy,normal*.0001f);font.drawInBatch(TerminalTypography.style(TerminalTypography.fit(text,max)),0,0,color,false,m,buffers,Font.DisplayMode.NORMAL,0,LightTexture.FULL_BRIGHT);}
 public void image(ResourceLocation tex,int tw,int th,int x,int y,int w,int h,float u0,float v0,float u1,float v1,int light){quad(tex,x,y,w,h,u0,v0,u1,v1,0xFF000000|(light<<16)|(light<<8)|light);}
 private void quad(ResourceLocation tex,int x,int y,int w,int h,float u0,float v0,float u1,float v1,int color){
  float l=x0+x*sx,r=x0+(x+w)*sx,t=y0+y*sy,b=y0+(y+h)*sy,z=z();var vc=buffers.getBuffer(RenderType.entityCutoutNoCull(tex));
  vertex(vc,l,t,z,u0,v0,color);vertex(vc,l,b,z,u0,v1,color);vertex(vc,r,b,z,u1,v1,color);vertex(vc,r,t,z,u1,v0,color);
 }
 private void vertex(VertexConsumer vc,float x,float y,float z,float u,float v,int color){vc.addVertex(pose.pose(),x,y,z).setColor((color>>16)&255,(color>>8)&255,color&255,255).setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose,0,0,normal);}
}
