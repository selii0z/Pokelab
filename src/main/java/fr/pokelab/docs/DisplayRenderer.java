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
 pose.pushPose();pose.translate(.5,0,.5);
 float angle=switch(s.getValue(DisplayBlock.FACING)){case EAST->-90;case SOUTH->180;case WEST->90;default->0;};
 pose.mulPose(Axis.YP.rotationDegrees(angle));pose.translate(-.5,0,-.5);
 face(pose,buffers,left,right,bottom,top,6.90f/16f,false,s.getValue(DisplayBlock.DOC),s.getValue(DisplayBlock.BRIGHTNESS),be.frontFill(),!s.getValue(DisplayBlock.AUTO)&&be.mode()==0?be.crop(false):Crop.NONE);
 var rear=be.rear();
 face(pose,buffers,left,right,bottom,top,9.10f/16f,true,rear.visibleDoc(),rear.brightness(),rear.fill(),rear.mode()==0?be.crop(true):Crop.NONE);
 pose.popPose();
 }
 private void face(PoseStack pose,MultiBufferSource buffers,float left,float right,float bottom,float top,float z,boolean rear,int doc,int brightness,boolean fill,Crop crop){
 if(doc!=30&&Catalog.find(doc)==null)return;
 float w=right-left,h=top-bottom,ratio=doc==30?1.5f:Catalog.ratio(doc),screenRatio=w/h;
 float u0=0,u1=1,v0=0,v1=1;
 if(fill&&crop.enabled()&&doc!=30){Crop c=crop.clamp(screenRatio,ratio);u0=c.u0(screenRatio,ratio);v0=c.v0(screenRatio,ratio);u1=u0+c.width(screenRatio,ratio);v1=v0+c.height(screenRatio,ratio);}
 else if(fill){if(screenRatio<ratio){float f=screenRatio/ratio;u0=(1-f)/2;u1=1-u0;}else{float f=ratio/screenRatio;v0=(1-f)/2;v1=1-v0;}}
 else{if(screenRatio<ratio){float nh=w/ratio;float m=(h-nh)/2;top-=m;bottom+=m;}else{float nw=h*ratio;float m=(w-nw)/2;left+=m;right-=m;}}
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
