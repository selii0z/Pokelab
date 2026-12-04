package io.github.selii0z.pokelab.energy;

import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.machine.*;
import io.github.selii0z.pokelab.chromatology.*;
import io.github.selii0z.pokelab.incubation.IncubatorEntity;
import io.github.selii0z.pokelab.ecology.RadarEntity;
import io.github.selii0z.pokelab.ecology.radio.RadioEntity;
import io.github.selii0z.pokelab.paleontology.*;
import io.github.selii0z.pokelab.biochemistry.PurifierEntity;
import io.github.selii0z.pokelab.genetics.ExtractorEntity;
import io.github.selii0z.pokelab.embryo.AnalyzerEntity;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.capabilities.*;

/** All cells of a consumer expose the same live, receive-only machine buffer. */
public final class MachineEnergyPorts {
    private MachineEnergyPorts(){}
    private static final class Registry {
        static final Block[] CONSUMERS=new Block[]{LabContent.SYNTHESIZER.get(),LabContent.INCUBATOR.get(),LabContent.INCUBATOR_2.get(),LabContent.INCUBATOR_3.get(),
            LabContent.RADAR.get(),LabContent.RADAR_2.get(),LabContent.RADAR_3.get(),LabContent.ANTENNA.get(),LabContent.RELAY.get(),
            LabContent.FOSSIL_STATION.get(),LabContent.CLEANER.get(),LabContent.PURIFIER.get(),LabContent.EXTRACTOR.get(),
            LabContent.CRYSTALLIZER.get(),LabContent.ANALYZER.get(),LabContent.EXCEPTIONAL_CHAMBER.get()};
    }
    public static boolean supported(Block block){
        for(Block b:Registry.CONSUMERS)if(b==block)return true;
        return false;
    }
    public static void register(RegisterCapabilitiesEvent event){
        event.registerBlock(Capabilities.EnergyStorage.BLOCK,MachineEnergyPorts::port,Registry.CONSUMERS);
    }
    public static BlockEntity controller(Level level,BlockPos pos){
        if(!level.hasChunkAt(pos))return null;
        var state=level.getBlockState(pos);
        var block=state.getBlock();
        if(!supported(block))return level.getBlockEntity(pos);
        BlockPos main=pos;
        if(block instanceof ExceptionalChamberBlockBase exceptional)main=exceptional.controllerPosition(level,pos,state);
        else if(block instanceof CubeMachineBlock cube)main=cube.machinePosition(level,pos,state);
        else if(block instanceof SquareMachineBlock square)main=square.machinePosition(level,pos,state);
        else if(block instanceof TallMachineBlock tall)main=tall.machinePosition(level,pos,state);
        if(main==null||!level.hasChunkAt(main))return null;
        var be=level.getBlockEntity(main);
        return be!=null&&!be.isRemoved()&&be.getBlockState().is(block)?be:null;
    }
    private static LabEnergyStorage storage(BlockEntity be){
        if(be instanceof SynthesizerEntity e)return e.energy();
        if(be instanceof IncubatorEntity e)return e.energy();
        if(be instanceof RadarEntity e)return e.energy();
        if(be instanceof RadioEntity e)return e.energy();
        if(be instanceof FossilStationEntity e)return e.energy();
        if(be instanceof CleanerEntity e)return e.energy();
        if(be instanceof PurifierEntity e)return e.energy();
        if(be instanceof ExtractorEntity e)return e.energy();
        if(be instanceof CrystallizerEntity e)return e.energy();
        if(be instanceof AnalyzerEntity e)return e.energy();
        return null;
    }
    private static IEnergyStorage port(Level level,BlockPos pos,BlockState state,BlockEntity ignored,Direction side){
        if(level.isClientSide||!supported(state.getBlock()))return null;
        var owner=controller(level,pos);
        if(owner==null)return null;
        var raw=storage(owner);
        IEnergyStorage target=owner instanceof ExceptionalChamberEntity chamber?chamber.energyPort(side):
            raw==null?null:new LiveEnergyPort(owner,raw);
        if(target==null)return null;
        if(owner.getBlockPos().equals(pos))return target;
        // Cached satellite handles cannot mutate a replaced or disconnected controller.
        return new IEnergyStorage(){
            private boolean live(){return level instanceof net.minecraft.server.level.ServerLevel server&&server.getServer().isSameThread()&&controller(level,pos)==owner;}
            @Override public int receiveEnergy(int amount,boolean simulate){return canReceive()?target.receiveEnergy(amount,simulate):0;}
            @Override public int extractEnergy(int amount,boolean simulate){return 0;}
            @Override public boolean canReceive(){return live()&&target.canReceive();}
            @Override public boolean canExtract(){return false;}
            @Override public int getEnergyStored(){return live()?target.getEnergyStored():0;}
            @Override public int getMaxEnergyStored(){return target.getMaxEnergyStored();}
        };
    }
}
