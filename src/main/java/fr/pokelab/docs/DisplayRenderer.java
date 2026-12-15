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
 BlockState s=be.getBlockState();if(!(s.getBlock() instanceof DisplayBlock block))return;
 int part=s.getValue(DisplayBlock.PART),doc=s.getValue(DisplayBlock.DOC),span=block.span();
 if(span==1&&part%2!=0)return;
 float screenW=span*16f-1.8f,screenH=25.7f;
 float w=Math.min(screenW,screenH*1.5f),h=w/1.5f;
 float u0=(span*16f-w)/2f,v0=.9f+(screenH-h)/2f;
 float u1=u0+w,v1=v0+h;
 float cellU=(part%2)*16f,cellV=part>=2?0f:16f;
 float a=Math.max(u0,cellU),b=Math.min(u1,cellU+16),c=Math.max(v0,cellV),d=Math.min(v1,cellV+16);
 if(a>=b||c>=d)return;
 float xL=1-(a-cellU)/16f,xR=1-(b-cellU)/16f,yT=1-(c-cellV)/16f,yB=1-(d-cellV)/16f,z=6.94f/16f;
 float ta=(a-u0)/w,tb=(b-u0)/w,tc=(c-v0)/h,td=(d-v0)/h;
 ResourceLocation tex=doc==30?ResourceLocation.fromNamespaceAndPath(DatabaseMod.ID,"textures/gui/standby.png"):Catalog.DOCS.get(doc-1).hd();
 int color=new int[]{102,179,255}[s.getValue(DisplayBlock.BRIGHTNESS)];
 pose.pushPose();pose.translate(.5,0,.5);
 float angle=switch(s.getValue(DisplayBlock.FACING)){case EAST->-90;case SOUTH->180;case WEST->90;default->0;};
 pose.mulPose(Axis.YP.rotationDegrees(angle));pose.translate(-.5,0,-.5);
 VertexConsumer vc=buffers.getBuffer(RenderType.entityCutoutNoCull(tex));
 var p=pose.last();
 vertex(vc,p,xL,yT,z,ta,tc,color);vertex(vc,p,xL,yB,z,ta,td,color);vertex(vc,p,xR,yB,z,tb,td,color);vertex(vc,p,xR,yT,z,tb,tc,color);
 pose.popPose();
 }
 private static void vertex(VertexConsumer vc,PoseStack.Pose p,float x,float y,float z,float u,float v,int color){
 vc.addVertex(p.pose(),x,y,z).setColor(color,color,color,255).setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(p,0,0,-1);
 }
 @Override public int getViewDistance(){return 48;}
}
