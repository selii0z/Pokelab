package io.github.selii0z.pokelab.ecology.radio;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import java.util.*;

/** Traversal is initiated by the powered radar. Offline or replaced nodes are never traversed. */
public final class RadioNetwork {
    private RadioNetwork(){}
    private record Edge(BlockPos source,RadioLinks.Target target){}
    public record Coverage(List<BlockPos> antennas,int nodes){
        public boolean detects(BlockPos center){
            for(BlockPos antenna:antennas)if(RadioRules.within((long)center.getX()-antenna.getX(),(long)center.getZ()-antenna.getZ(),RadioRules.ANTENNA_RANGE))return true;
            return false;
        }
    }
    private static boolean within(BlockPos a,BlockPos b,int radius){return RadioRules.within((long)a.getX()-b.getX(),(long)a.getZ()-b.getZ(),radius);}
    public static Coverage collect(ServerLevel level,BlockPos origin,RadioLinks links){
        Set<BlockPos> seen=new HashSet<>();List<BlockPos> antennas=new ArrayList<>();ArrayDeque<Edge> queue=new ArrayDeque<>();
        for(var target:links.targets())queue.add(new Edge(origin,target));
        int inspected=0,nodes=0;
        // An edge budget also caps work for stale, invalid, duplicate, or unloaded targets.
        while(!queue.isEmpty()&&nodes<RadioRules.MAX_NODES&&inspected<RadioRules.MAX_LINKS*(RadioRules.MAX_NODES+1)){
            Edge edge=queue.remove();inspected++;
            BlockPos pos=edge.target.pos();
            if(pos.equals(origin)||seen.contains(pos)||!within(edge.source,pos,RadioRules.LINK_RANGE)||!within(origin,pos,RadioRules.MAX_RANGE)||!level.hasChunkAt(pos))continue;
            if(!(level.getBlockEntity(pos) instanceof RadioEntity node)||!node.links().identity().equals(edge.target.id())||!node.online(level.getGameTime()))continue;
            seen.add(pos);nodes++;
            if(node.antenna())antennas.add(pos);
            else for(var target:node.links().targets())queue.add(new Edge(pos,target));
        }
        return new Coverage(List.copyOf(antennas),nodes);
    }
}
