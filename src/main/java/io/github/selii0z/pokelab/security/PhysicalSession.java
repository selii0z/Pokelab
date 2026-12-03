package io.github.selii0z.pokelab.security;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
/** Server-authoritative guard; never inspect a block in an unloaded chunk. */
public final class PhysicalSession {
    private PhysicalSession(){}
    public static boolean actor(Player viewer,Player actor){
        return actor!=null&&SessionRules.actor(viewer==actor,actor.isAlive(),actor.isSpectator());
    }
    public static boolean valid(Player viewer,Player actor,ContainerLevelAccess access,Block block,BlockEntity expected){
        if(!actor(viewer,actor)||!(actor instanceof ServerPlayer server))return false;
        return access.evaluate((level,pos)->{
            if(level!=server.serverLevel()||!level.hasChunkAt(pos))return false;
            double distance=actor.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5);
            if(!(distance>=0&&distance<=64))return false;
            return SessionRules.location(true,true,distance,level.getBlockState(pos).is(block),
                expected==null||!expected.isRemoved()&&level.getBlockEntity(pos)==expected);
        },false);
    }
}
