package io.github.selii0z.pokelab.energy;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import java.util.*;

/** Passive routing, bounded to 128 loaded cables per source. Low-rate paths share a source-local allowance. */
public final class EnergyNetwork {
    public static final int MAX_CABLES=128,BASIC_RATE=160;
    private static final Direction[] DIRECTIONS=Direction.values();
    private EnergyNetwork(){}
    private record Port(BlockPos pos,Direction side){}
    private enum Cell { UNLOADED, OTHER, BASIC, ADVANCED;
        boolean cable(){return this==BASIC||this==ADVANCED;}
    }
    private static Cell classify(Level level,BlockPos pos){
        if(!level.hasChunkAt(pos))return Cell.UNLOADED;
        var state=level.getBlockState(pos);
        if(!(state.getBlock() instanceof CableBlock))return Cell.OTHER;
        return state.is(LabContent.ADVANCED_CABLE.get())?Cell.ADVANCED:Cell.BASIC;
    }
    public static int push(Level level,BlockPos origin,Direction[] outputs,LabEnergyStorage source,int max,boolean allowBatteries){
        if(level.isClientSide)return 0;
        int available=source.extractEnergy(max,true);
        if(available<=0)return 0;
        var topology=new TraversalMemo<BlockPos,Cell>(p->classify(level,p));
        List<BlockPos> seeds=new ArrayList<>(6);
        Map<Port,Boolean> endpoints=new LinkedHashMap<>();
        for(Direction dir:outputs){
            BlockPos neighbor=origin.relative(dir);
            if(topology.get(neighbor)==Cell.UNLOADED)continue;
            if(topology.get(neighbor).cable())seeds.add(neighbor);
            else endpoints.put(new Port(neighbor,dir.getOpposite()),true);
        }
        var cables=BoundedNetwork.visit(seeds,p->{
            List<BlockPos> adjacent=new ArrayList<>(6);
            for(Direction dir:DIRECTIONS){BlockPos n=p.relative(dir);if(!n.equals(origin)&&topology.get(n).cable())adjacent.add(n);}
            return adjacent;
        },MAX_CABLES);
        Set<BlockPos> visited=new HashSet<>(cables);
        // Find paths that are entirely reinforced, using only the already bounded set.
        Set<BlockPos> fast=available<=BASIC_RATE?Set.of():new HashSet<>(BoundedNetwork.visit(
            seeds.stream().filter(p->visited.contains(p)&&topology.get(p)==Cell.ADVANCED).toList(),
            p->{List<BlockPos> adjacent=new ArrayList<>(6);
                for(Direction dir:DIRECTIONS){BlockPos n=p.relative(dir);if(visited.contains(n)&&topology.get(n)==Cell.ADVANCED)adjacent.add(n);}
                return adjacent;
            },MAX_CABLES));
        for(BlockPos p:cables)for(Direction dir:DIRECTIONS){
            BlockPos n=p.relative(dir);
            if(!n.equals(origin)&&topology.get(n)==Cell.OTHER)endpoints.merge(new Port(n,dir.getOpposite()),fast.contains(p),(a,b)->a||b);
        }
        List<Port> consumers=new ArrayList<>(),batteries=new ArrayList<>();
        for(Port port:endpoints.keySet()){
            if(port.pos.equals(origin))continue;
            var be=MachineEnergyPorts.controller(level,port.pos);
            if(be instanceof BatteryEntity){if(allowBatteries)batteries.add(port);}
            else if(be!=null)consumers.add(port);
        }
        // Prefer fast routes for each endpoint, keeping the previous consumer-before-buffer priority.
        Set<BlockPos> served=new HashSet<>();
        TransferBudget basic=new TransferBudget(BASIC_RATE);
        int remaining=send(level,source,available,consumers,endpoints,true,basic,served);
        if(remaining>0)remaining=send(level,source,remaining,consumers,endpoints,false,basic,served);
        if(remaining>0&&allowBatteries)remaining=send(level,source,remaining,batteries,endpoints,true,basic,served);
        if(remaining>0&&allowBatteries)remaining=send(level,source,remaining,batteries,endpoints,false,basic,served);
        return available-remaining;
    }
    private static int send(Level level,LabEnergyStorage source,int remaining,List<Port> ports,Map<Port,Boolean> paths,boolean fast,TransferBudget basic,Set<BlockPos> served){
        if(ports.isEmpty())return remaining;
        long tick=level.getGameTime();int start=(int)Math.floorMod(tick,(long)ports.size());
        for(int i=0;i<ports.size()&&remaining>0;i++){
            Port port=ports.get((start+i)%ports.size());
            if(paths.get(port)!=fast||!level.hasChunkAt(port.pos))continue;
            var owner=MachineEnergyPorts.controller(level,port.pos);
            BlockPos identity=owner==null?port.pos:owner.getBlockPos();
            if(served.contains(identity))continue;
            var target=level.getCapability(Capabilities.EnergyStorage.BLOCK,port.pos,port.side);
            if(target==null||!target.canReceive())continue;
            int offered=source.extractEnergy(fast?remaining:basic.offer(tick,remaining),true);
            if(offered<=0)break;
            int accepted=Math.max(0,Math.min(offered,target.receiveEnergy(offered,false)));
            if(accepted>0){source.extractEnergy(accepted,false);remaining-=accepted;served.add(identity);if(!fast)basic.spend(tick,accepted);}
        }
        return remaining;
    }
}
