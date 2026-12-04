package io.github.selii0z.pokelab.energy;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.neoforge.capabilities.Capabilities;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import io.github.selii0z.pokelab.security.SecuredMachine;
import io.github.selii0z.pokelab.paleontology.*;
import io.github.selii0z.pokelab.biochemistry.PurifierEntity;
import io.github.selii0z.pokelab.genetics.ExtractorEntity;
import io.github.selii0z.pokelab.chromatology.CrystallizerEntity;
import io.github.selii0z.pokelab.embryo.AnalyzerEntity;

/** Read-only, only loaded adjacent Pokelab energy endpoints. No traversal through machines. */
public final class MonitorNetwork {
    public static final int IDLE=0,ACTIVE=1,PAUSED=2,BUFFER=3,UNKNOWN=4;
    private MonitorNetwork(){}
    public record Machine(BlockPos pos,String id,LabEnergyStorage source,int stored,int capacity,int status,long generated,long consumed,SecuredMachine secure){}
    public record Snapshot(List<Machine> machines,int cables,boolean limited,boolean unloaded){}
    private static boolean cable(Level l,BlockPos p){return l.hasChunkAt(p)&&l.getBlockState(p).getBlock() instanceof CableBlock;}
    private static List<BlockPos> neighbors(BlockPos p){return Arrays.stream(Direction.values()).map(p::relative).toList();}
    private static int status(BlockEntity be){
        if(be instanceof BatteryEntity)return BUFFER;
        int s=be instanceof CleanerEntity x?x.status():be instanceof FossilStationEntity x?x.status():be instanceof PurifierEntity x?x.status():be instanceof ExtractorEntity x?x.status():be instanceof CrystallizerEntity x?x.status():-1;
        if(s==2)return PAUSED;
        if(be instanceof AnalyzerEntity x&&x.status()==3)return PAUSED;
        var state=be.getBlockState();
        for(var property:state.getProperties())if(property instanceof BooleanProperty active&&active.getName().equals("active"))return state.getValue(active)?ACTIVE:IDLE;
        return UNKNOWN;
    }
    public static Snapshot read(Level level,BlockPos origin){return read(level,origin,null);}
    public static Snapshot read(Level level,BlockPos origin,ServerPlayer viewer){
        var topology=new TraversalMemo<BlockPos,Boolean>(p->cable(level,p));
        List<BlockPos> seeds=neighbors(origin).stream().filter(topology::get).toList();
        var cables=BoundedNetwork.visit(seeds,p->neighbors(p).stream().filter(topology::get).toList(),MonitorMath.CABLES);
        Set<BlockPos> candidates=new LinkedHashSet<>(neighbors(origin));boolean unloaded=false;
        for(BlockPos p:cables)candidates.addAll(neighbors(p));
        List<Machine> machines=new ArrayList<>();boolean limited=cables.size()>=MonitorMath.CABLES;
        Set<BlockPos> seen=new HashSet<>();
        for(BlockPos pos:candidates){
            if(pos.equals(origin))continue;
            if(!level.hasChunkAt(pos)){unloaded=true;continue;}
            if(topology.get(pos))continue;
            var be=MachineEnergyPorts.controller(level,pos);if(be==null||!seen.add(be.getBlockPos()))continue;
            pos=be.getBlockPos();
            SecuredMachine secure=be instanceof SecuredMachine s?s:null;
            if(viewer!=null&&secure!=null&&!secure.security().accesses(viewer))continue;
            var id=BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock());if(!id.getNamespace().equals("pokelab"))continue;
            var cap=be instanceof BatteryEntity battery?battery.telemetry():level.getCapability(Capabilities.EnergyStorage.BLOCK,pos,null);
            LabEnergyStorage source=cap instanceof LiveEnergyPort port?port.telemetry():cap instanceof LabEnergyStorage raw?raw:null;
            if(source==null)continue;
            if(machines.size()>=MonitorMath.MACHINES){limited=true;break;}
            machines.add(new Machine(pos,id.getPath(),source,source.getEnergyStored(),source.getMaxEnergyStored(),status(be),source.generated(),source.consumed(),secure));
        }
        machines.sort(Comparator.comparingLong(m->m.pos().asLong()));
        return new Snapshot(List.copyOf(machines),cables.size(),limited,unloaded);
    }
}
