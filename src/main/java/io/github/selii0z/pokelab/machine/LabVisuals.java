package io.github.selii0z.pokelab.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

/** Local ambient effects only, called from animateTick, never a server ticker. */
public final class LabVisuals {
    private LabVisuals(){}
    private static final ParticleOptions BLUE=new DustParticleOptions(new Vector3f(.32f,.69f,1f),.65f);
    private static final ParticleOptions TEAL=new DustParticleOptions(new Vector3f(.24f,.90f,.76f),.65f);
    private static final ParticleOptions VIOLET=new DustParticleOptions(new Vector3f(.70f,.39f,.98f),.75f);
    private static final ParticleOptions GREEN=new DustParticleOptions(new Vector3f(.38f,.88f,.40f),.65f);
    public enum Style {
        INCUBATION(BLUE), GENETICS(TEAL), CHROMATIC(VIOLET), ECOLOGY(GREEN);
        final ParticleOptions dust;
        Style(ParticleOptions dust){this.dust=dust;}
    }
    /** One small accent at most per sampled tick, in free air in front of the instrument. */
    public static void front(Level level,BlockPos pos,Direction facing,RandomSource random,Style style){
        if(!level.isClientSide||random.nextInt(5)!=0||!level.isEmptyBlock(pos.relative(facing)))return;
        double side=(random.nextDouble()-.5)*.62;
        double x=pos.getX()+.5+facing.getStepX()*.54-facing.getStepZ()*side;
        double z=pos.getZ()+.5+facing.getStepZ()*.54+facing.getStepX()*side;
        level.addParticle(style.dust,x,pos.getY()+.30+random.nextDouble()*.55,z,0,.012,0);
    }
    /** The caller supplies the real height of a vertical instrument. */
    public static void above(Level level,BlockPos pos,int height,RandomSource random,Style style){
        if(!level.isClientSide||random.nextInt(5)!=0||!level.isEmptyBlock(pos.above(height)))return;
        level.addParticle(style.dust,pos.getX()+.25+random.nextDouble()*.5,
            pos.getY()+height+.06,pos.getZ()+.25+random.nextDouble()*.5,0,.018,0);
    }
}
