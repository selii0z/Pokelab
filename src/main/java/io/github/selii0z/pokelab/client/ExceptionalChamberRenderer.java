package io.github.selii0z.pokelab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.selii0z.pokelab.chromatology.ExceptionalChamberBlock;
import io.github.selii0z.pokelab.chromatology.ExceptionalChamberBlockBase;
import io.github.selii0z.pokelab.chromatology.ExceptionalChamberEntity;
import io.github.selii0z.pokelab.chromatology.ExceptionalChamberMotion;
import io.github.selii0z.pokelab.chromatology.ExceptionalChamberVisual;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** One renderer per controller; no extra entities, packets or client tickers. */
public final class ExceptionalChamberRenderer implements BlockEntityRenderer<ExceptionalChamberEntity> {
    private final BlockRenderDispatcher blocks;
    public ExceptionalChamberRenderer(BlockEntityRendererProvider.Context context){blocks=context.getBlockRenderDispatcher();}
    @Override public boolean shouldRenderOffScreen(ExceptionalChamberEntity chamber){return true;}
    @Override public int getViewDistance(){return 40;}
    @Override public void render(ExceptionalChamberEntity chamber,float partial,PoseStack pose,
                                 MultiBufferSource buffers,int light,int overlay){
        var level=chamber.getLevel();
        BlockState state=chamber.getBlockState();
        if(level==null||!(state.getBlock() instanceof ExceptionalChamberBlock block)
                ||!ExceptionalChamberBlockBase.controller(state)
                ||!block.complete(level,chamber.getBlockPos(),state))return;
        Direction front=state.getValue(ExceptionalChamberBlockBase.FACING);
        int mode=state.getValue(ExceptionalChamberBlock.VISUAL);
        var frame=ExceptionalChamberMotion.frame(level.getGameTime(),partial,mode);
        pose.pushPose();
        pose.translate(.5-front.getStepX(),0,.5-front.getStepZ());
        int lit=mode!=ExceptionalChamberVisual.OFF?net.minecraft.client.renderer.LightTexture.pack(15,15):light;
        pose.pushPose();
        pose.translate(0,frame.crystalY(),0);
        pose.mulPose(Axis.YP.rotationDegrees(frame.crystalDegrees()));
        // Faceted stepped crystal with a rotating diamond profile.
        pose.mulPose(Axis.YP.rotationDegrees(45));
        crystal(pose,buffers,lit,overlay);
        pose.popPose();
        if(mode!=ExceptionalChamberVisual.OFF){
            ring(pose,buffers,.88,frame.lowerDegrees(),frame.pulse(),mode,lit,overlay);
            ring(pose,buffers,2.12,frame.upperDegrees(),1-frame.pulse(),mode,lit,overlay);
        }
        pose.popPose();
    }
    private void crystal(PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        BlockState amethyst=Blocks.AMETHYST_BLOCK.defaultBlockState();
        double[] widths={.125,.3125,.5,.625,.5,.3125,.125};
        double[] heights={.125,.125,.1875,.1875,.125,.125,.0625};
        double y=-.4375;
        for(int i=0;i<widths.length;i++){
            double w=widths[i],h=heights[i];
            cube(amethyst,pose,buffers,-w/2,y,-w/2,w,h,w,light,overlay);y+=h;
        }
    }
    private void ring(PoseStack pose,MultiBufferSource buffers,double y,float angle,float pulse,int mode,int light,int overlay){
        pose.pushPose();pose.translate(0,y,0);pose.mulPose(Axis.YP.rotationDegrees(angle));
        for(int i=0;i<12;i++){
            pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(i*30f));
            double width=.12+.05*pulse;
            BlockState material=(switch(mode){
                case ExceptionalChamberVisual.PAUSED -> i%3==0?Blocks.ORANGE_CONCRETE:Blocks.YELLOW_CONCRETE;
                case ExceptionalChamberVisual.READY -> i%3==0?Blocks.LIME_CONCRETE:Blocks.GREEN_CONCRETE;
                case ExceptionalChamberVisual.WORKING -> i%3==0?Blocks.WHITE_CONCRETE:Blocks.MAGENTA_CONCRETE;
                default -> i%3==0?Blocks.MAGENTA_CONCRETE:Blocks.PURPLE_CONCRETE;
            }).defaultBlockState();
            cube(material,pose,buffers,-width/2,-.035,.61,width,.07,.19,light,overlay);
            pose.popPose();
        }
        pose.popPose();
    }
    private void cube(BlockState block,PoseStack pose,MultiBufferSource buffers,double x,double y,double z,
                      double w,double h,double d,int light,int overlay){
        pose.pushPose();pose.translate(x,y,z);pose.scale((float)w,(float)h,(float)d);
        blocks.renderSingleBlock(block,pose,buffers,light,overlay);
        pose.popPose();
    }
}
