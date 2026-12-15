package fr.pokelab.docs;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public final class DisplayRenderer implements BlockEntityRenderer<DisplayConfig> {
 public DisplayRenderer(BlockEntityRendererProvider.Context context){}
 @Override public void render(DisplayConfig be,float delta,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
 BlockState s=be.getBlockState();if(!(s.getBlock() instanceof DisplayBlock block)||s.getValue(DisplayBlock.PART)!=0)return;
 int span=block.span();
 float left=span==2?-15f/16f:1f/16f,right=15f/16f,top=31f/16f,bottom=span==2?11f/16f:5.5f/16f;
 if(block.mounted()){left=switch(span){case 3->-30.5f/16f;case 4->-15f/16f;case 5->-14f/16f;default->1f/16f;};right=span==3?14.5f/16f:span==5?14f/16f:15f/16f;top=span<=4?31f/16f:15f/16f;bottom=1f/16f;}
 pose.pushPose();pose.translate(.5,0,.5);
 float angle=switch(s.getValue(DisplayBlock.FACING)){case EAST->-90;case SOUTH->180;case WEST->90;default->0;};
 pose.mulPose(Axis.YP.rotationDegrees(angle));pose.translate(-.5,0,-.5);
 if(span==6){renderMini(be,pose,buffers);pose.popPose();return;}
 drawFace(be,pose,buffers,left,right,bottom,top,(block.mounted()?14.9f:6.90f)/16f,false);
 if(!block.mounted())drawFace(be,pose,buffers,left,right,bottom,top,9.10f/16f,true);
 pose.popPose();
 }
 private static final ResourceLocation MINI_WHITE=ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"textures/gui/terminal_white.png");
 private void renderMini(DisplayConfig be,PoseStack pose,MultiBufferSource buffers){
  pose.pushPose();pose.translate(.5,.5,.5);pose.mulPose(Axis.YP.rotationDegrees(be.swivel()));pose.mulPose(Axis.XP.rotationDegrees(be.tilt()));pose.translate(-.5,-.5,-.5);
  float a=(float)(.5-MiniGeometry.HALF),b=(float)(.5+MiniGeometry.HALF),z0=(float)(.5-MiniGeometry.DEPTH),z1=(float)(.5+MiniGeometry.DEPTH);
  VertexConsumer vc=buffers.getBuffer(RenderType.entityCutoutNoCull(MINI_WHITE));var p=pose.last();
  float low=(float)(.5-MiniGeometry.IMAGE),high=(float)(.5+MiniGeometry.IMAGE);
  // Four bezel strips instead of a solid overlapping front; use the tested document renderer for the centre.
  quad(vc,p,a,b,z0,a,high,z0,b,high,z0,b,b,z0,19,0,0,-1);
  quad(vc,p,a,low,z0,a,a,z0,b,a,z0,b,low,z0,19,0,0,-1);
  quad(vc,p,a,high,z0,a,low,z0,low,low,z0,low,high,z0,19,0,0,-1);
  quad(vc,p,high,high,z0,high,low,z0,b,low,z0,b,high,z0,19,0,0,-1);
  quad(vc,p,b,b,z1,b,a,z1,a,a,z1,a,b,z1,33,0,0,1);
  quad(vc,p,a,b,z1,a,a,z1,a,a,z0,a,b,z0,29,-1,0,0);
  quad(vc,p,b,b,z0,b,a,z0,b,a,z1,b,b,z1,29,1,0,0);
  quad(vc,p,a,b,z1,a,b,z0,b,b,z0,b,b,z1,42,0,1,0);
  quad(vc,p,a,a,z0,a,a,z1,b,a,z1,b,a,z0,24,0,-1,0);
  // Backing is behind the image; additional depth separation avoids shader/depth fighting.
  quad(vc,p,low,high,z0+.012f,low,low,z0+.012f,high,low,z0+.012f,high,high,z0+.012f,8,0,0,-1);
  drawFace(be,pose,buffers,low,high,low,high,z0-.024f,false);
  pose.popPose();
 }
 private static void quad(VertexConsumer vc,PoseStack.Pose p,float x1,float y1,float z1,float x2,float y2,float z2,float x3,float y3,float z3,float x4,float y4,float z4,int c,float nx,float ny,float nz){
  miniVertex(vc,p,x1,y1,z1,0,0,c,nx,ny,nz);miniVertex(vc,p,x2,y2,z2,0,1,c,nx,ny,nz);miniVertex(vc,p,x3,y3,z3,1,1,c,nx,ny,nz);miniVertex(vc,p,x4,y4,z4,1,0,c,nx,ny,nz);
 }
 private static void miniVertex(VertexConsumer vc,PoseStack.Pose p,float x,float y,float z,float u,float v,int c,float nx,float ny,float nz){vc.addVertex(p.pose(),x,y,z).setColor(c,c,c,255).setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(p,nx,ny,nz);}
 private void drawFace(DisplayConfig be,PoseStack pose,MultiBufferSource buffers,float left,float right,float bottom,float top,float z,boolean rear){
  var v=TerminalLayout.View.of(be,rear);
  if(!v.locked()){TerminalLayout.draw(new WorldTerminalCanvas(pose.last(),buffers,left,right,bottom,top,z,rear,v.span()),v,be.terminal(rear));return;}
  face(pose,buffers,left,right,bottom,top,z,rear,v.doc(),v.brightness(),v.fill(),v.crop());
 }
 private void face(PoseStack pose,MultiBufferSource buffers,float left,float right,float bottom,float top,float z,boolean rear,int doc,int brightness,boolean fill,Crop crop){
 if(doc!=30&&Catalog.find(doc)==null)return;
 float w=right-left,h=top-bottom,ratio=doc==30?1.5f:Catalog.ratio(doc),screenRatio=w/h;
 var p0=DisplayProjection.of(screenRatio,ratio,fill,doc==30?Crop.NONE:crop);if(p0.right()<=p0.left()||p0.bottom()<=p0.top())return;
 float originalLeft=left,originalTop=top;
 left=originalLeft+w*p0.left();right=originalLeft+w*p0.right();
 top=originalTop-h*p0.top();bottom=originalTop-h*p0.bottom();
 float u0=p0.u0(),u1=p0.u1(),v0=p0.v0(),v1=p0.v1();
 ResourceLocation tex=doc==30?ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"textures/gui/standby.png"):Catalog.byId(doc).hd();
 int color=new int[]{102,179,255}[brightness];
 VertexConsumer vc=buffers.getBuffer(RenderType.entityCutoutNoCull(tex));var p=pose.last();
 float l=rear?left:right,r=rear?right:left,n=rear?1:-1;
 vertex(vc,p,l,top,z,u0,v0,color,n);vertex(vc,p,l,bottom,z,u0,v1,color,n);vertex(vc,p,r,bottom,z,u1,v1,color,n);vertex(vc,p,r,top,z,u1,v0,color,n);
 }
 private static void vertex(VertexConsumer vc,PoseStack.Pose p,float x,float y,float z,float u,float v,int color,float normal){
 vc.addVertex(p.pose(),x,y,z).setColor(color,color,color,255).setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(p,0,0,normal);
 }
 @Override public int getViewDistance(){return 48;}
 @Override public boolean shouldRenderOffScreen(DisplayConfig be){return be.getBlockState().getValue(DisplayBlock.PART)==0;}
}
