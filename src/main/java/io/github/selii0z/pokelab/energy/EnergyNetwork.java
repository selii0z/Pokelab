package io.github.selii0z.pokelab.energy;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import java.util.*;

/** Passive cable routing. Only a source's server tick initiates transfers.
 * Cables store no FE, have no block entities and never load chunks.
 */
public final class EnergyNetwork {
    public static final int MAX_CABLES=128;
    private static final Direction[] DIRECTIONS=Direction.values();
    private EnergyNetwork(){}
    private record Port(BlockPos pos,Direction side){}
    private static boolean cable(Level level,BlockPos pos){return level.hasChunkAt(pos)&&level.getBlockState(pos).is(LabContent.CABLE.get());}
    public static int push(Level level,BlockPos origin,Direction[] outputs,LabEnergyStorage source,int max,boolean allowBatteries){
        if(level.isClientSide)return 0;
        int available=source.extractEnergy(max,true);
        if(available<=0)return 0;
        List<BlockPos> seeds=new ArrayList<>(6);
        Set<Port> endpoints=new LinkedHashSet<>();
        for(Direction dir:outputs){
            BlockPos neighbor=origin.relative(dir);
            if(!level.hasChunkAt(neighbor))continue;
            if(cable(level,neighbor))seeds.add(neighbor);
            else endpoints.add(new Port(neighbor,dir.getOpposite()));
        }
        var cables=BoundedNetwork.visit(seeds,p->{
            List<BlockPos> adjacent=new ArrayList<>(6);
            for(Direction dir:DIRECTIONS){BlockPos n=p.relative(dir);if(!n.equals(origin)&&cable(level,n))adjacent.add(n);}
            return adjacent;
        },MAX_CABLES);
        for(BlockPos p:cables)for(Direction dir:DIRECTIONS){
            BlockPos n=p.relative(dir);
            if(!n.equals(origin)&&level.hasChunkAt(n)&&!cable(level,n))endpoints.add(new Port(n,dir.getOpposite()));
        }
        List<Port> consumers=new ArrayList<>(),batteries=new ArrayList<>();
        for(Port port:endpoints){
            if(port.pos.equals(origin))continue;
            if(level.getBlockState(port.pos).is(LabContent.BATTERY.get())){
                if(allowBatteries)batteries.add(port);
            }else if(level.getBlockEntity(port.pos)!=null)consumers.add(port);
        }
        // Rotate the start position each tick; prioritize machines over buffer batteries.
        Set<BlockPos> served=new HashSet<>();
        int remaining=send(level,source,available,consumers,served);
        if(remaining>0&&allowBatteries)remaining=send(level,source,remaining,batteries,served);
        return available-remaining;
    }
    private static int send(Level level,LabEnergyStorage source,int remaining,List<Port> ports,Set<BlockPos> served){
        if(ports.isEmpty())return remaining;
        int start=(int)Math.floorMod(level.getGameTime(),(long)ports.size());
        for(int i=0;i<ports.size()&&remaining>0;i++){
            Port port=ports.get((start+i)%ports.size());
            if(served.contains(port.pos)||!level.hasChunkAt(port.pos))continue;
            var target=level.getCapability(Capabilities.EnergyStorage.BLOCK,port.pos,port.side);
            if(target==null||!target.canReceive())continue;
            int offered=source.extractEnergy(remaining,true);
            if(offered<=0)break;
            int accepted=Math.max(0,Math.min(offered,target.receiveEnergy(offered,false)));
            if(accepted>0){source.extractEnergy(accepted,false);remaining-=accepted;served.add(port.pos);}
        }
        return remaining;
    }
}
