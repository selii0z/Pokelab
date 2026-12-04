package io.github.selii0z.pokelab.chromatology;

import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.security.MachineAccess;
import io.github.selii0z.pokelab.security.SecuredMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Sole controller. Production remains disabled until qualified recipes exist. */
public final class ExceptionalChamberEntity extends BlockEntity implements SecuredMachine,net.minecraft.world.MenuProvider {
    private final MachineAccess access=new MachineAccess();
    private final ExceptionalChamberStorage storage=new ExceptionalChamberStorage(this::setChanged);
    private final io.github.selii0z.pokelab.energy.TransferBudget inbound=new io.github.selii0z.pokelab.energy.TransferBudget(ExceptionalChamberStorage.RECEIVE);
    private final net.neoforged.neoforge.energy.IEnergyStorage inputPort=new net.neoforged.neoforge.energy.IEnergyStorage(){
        @Override public int receiveEnergy(int amount,boolean simulate){
            if(amount<=0||!canReceive())return 0;
            long now=level.getGameTime();
            int accepted=storage.receive(inbound.offer(now,amount),simulate);
            if(!simulate)inbound.spend(now,accepted);
            return accepted;
        }
        @Override public int extractEnergy(int amount,boolean simulate){return 0;}
        @Override public int getEnergyStored(){return portLive()?storage.energy():0;}
        @Override public int getMaxEnergyStored(){return ExceptionalChamberStorage.CAPACITY;}
        @Override public boolean canReceive(){return portLive();}
        @Override public boolean canExtract(){return false;}
    };
    private boolean portLive(){
        return level instanceof net.minecraft.server.level.ServerLevel server
            &&server.getServer().isSameThread()&&intact()&&access.external();
    }
    /** The front and bottom of the controller are the only exposed FE inputs.
     * Each handle rechecks the side, since cached capabilities may outlive rotation.
     */
    public net.neoforged.neoforge.energy.IEnergyStorage energyPort(net.minecraft.core.Direction side){
        if(!portSide(side))return null;
        return new net.neoforged.neoforge.energy.IEnergyStorage(){
            @Override public int receiveEnergy(int amount,boolean simulate){return canReceive()?inputPort.receiveEnergy(amount,simulate):0;}
            @Override public int extractEnergy(int amount,boolean simulate){return 0;}
            @Override public int getEnergyStored(){return canReceive()?inputPort.getEnergyStored():0;}
            @Override public int getMaxEnergyStored(){return inputPort.getMaxEnergyStored();}
            @Override public boolean canReceive(){return inputPort.canReceive()&&portSide(side);}
            @Override public boolean canExtract(){return false;}
        };
    }
    private boolean portSide(net.minecraft.core.Direction side){
        return side!=null&&getBlockState().getBlock() instanceof ExceptionalChamberBlock
            &&(side==net.minecraft.core.Direction.DOWN||side==getBlockState().getValue(ExceptionalChamberBlockBase.FACING));
    }
    public static void tick(net.minecraft.world.level.Level level,BlockPos pos,BlockState state,ExceptionalChamberEntity machine){
        if(level.isClientSide)return;
        // Presentation state only; no inventory or owner data is sent to clients.
        if(Math.floorMod(level.getGameTime()+pos.asLong(),10)==0){
            boolean powered=machine.intact()&&machine.energy()>0;
            BlockState current=level.getBlockState(pos);
            if(current.getBlock() instanceof ExceptionalChamberBlock&&ExceptionalChamberBlockBase.controller(current)
                    &&current.getValue(ExceptionalChamberBlock.POWERED)!=powered)
                level.setBlock(pos,current.setValue(ExceptionalChamberBlock.POWERED,powered),net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
        BlockState visual=level.getBlockState(pos);
        if(visual.getBlock() instanceof ExceptionalChamberBlock&&ExceptionalChamberBlockBase.controller(visual)){
            boolean powered=visual.getValue(ExceptionalChamberBlock.POWERED);
            long now=level.getGameTime(),key=pos.asLong();
            if(ExceptionalChamberEffects.humTick(now,key,powered)&&machine.intact())
                io.github.selii0z.pokelab.sound.LabSounds.play(level,pos,io.github.selii0z.pokelab.sound.LabSounds.EXCEPTIONAL_HUM,.18f,.82f);
            if(ExceptionalChamberEffects.chimeTick(now,key,powered)&&machine.intact())
                io.github.selii0z.pokelab.sound.LabSounds.play(level,pos,io.github.selii0z.pokelab.sound.LabSounds.EXCEPTIONAL_CHIME,.16f,1.22f);
        }
        if(!machine.storage.locked()||!machine.intact())return;
        // Never start or resume production until an approved server policy exists.
        machine.storage.tick(null,new ExceptionalCycle.Gate(false,false,false,false,false),s->false,level.registryAccess());
    }
    private static final net.minecraft.core.particles.DustParticleOptions VIOLET=new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.72f,.28f,.98f),.65f);
    private static final net.minecraft.core.particles.DustParticleOptions PALE=new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(.93f,.68f,1f),.4f);
    public static void clientTick(net.minecraft.world.level.Level level,BlockPos pos,BlockState state,ExceptionalChamberEntity machine){
        if(!level.isClientSide||!ExceptionalChamberEffects.particleTick(level.getGameTime(),pos.asLong(),state.getValue(ExceptionalChamberBlock.POWERED))||!machine.intact())return;
        var front=state.getValue(ExceptionalChamberBlockBase.FACING);
        double x=pos.getX()+.5-front.getStepX(),z=pos.getZ()+.5-front.getStepZ();
        double angle=Math.floorMod(level.getGameTime(),240L)*Math.PI/60;
        for(int i=0;i<2;i++){
            double theta=angle+i*Math.PI;
            level.addParticle(VIOLET,x+.65*Math.cos(theta),pos.getY()+.92+i*1.16,z+.65*Math.sin(theta),0,.008,0);
        }
        var random=level.random;
        level.addParticle(PALE,x+(random.nextDouble()-.5)*.8,pos.getY()+1.3+random.nextDouble()*.4,z+(random.nextDouble()-.5)*.8,0,.014,0);
    }
    public ExceptionalChamberEntity(BlockPos pos,BlockState state){
        super(LabContent.EXCEPTIONAL_CHAMBER_ENTITY.get(),pos,state);
    }
    @Override public MachineAccess security(){return access;}
    @Override public boolean productionResearch(ServerPlayer player){return CrystallizerBlock.allowed(player);}
    public boolean intact(){
        return level!=null&&!isRemoved()&&level.hasChunkAt(worldPosition)
            &&level.getBlockEntity(worldPosition)==this
            &&level.getBlockState(worldPosition).getBlock() instanceof ExceptionalChamberBlock block
            &&block.complete(level,worldPosition,level.getBlockState(worldPosition));
    }
    public boolean canInspect(Player player){
        return level!=null&&!level.isClientSide&&player.level()==level&&player.isAlive()
            &&!player.isSpectator()&&player.distanceToSqr(worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5)<=64
            &&intact()&&access.accesses(player);
    }
    @Override public net.minecraft.network.chat.Component getDisplayName(){return net.minecraft.network.chat.Component.translatable("block.pokelab.exceptional_chamber");}
    @Override public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id,net.minecraft.world.entity.player.Inventory inv,Player player){
        return canInspect(player)?new ExceptionalChamberMenu(id,inv,this):null;
    }
    boolean locked(){return storage.locked();}
    long reservationRevision(){return storage.revision();}
    boolean canRecover(Player p){
        return canInspect(p)&&access.manages(p)&&storage.locked();
    }
    boolean recover(Player p,long expectedRevision){
        if(!canRecover(p)||expectedRevision!=storage.revision())return false;
        // Ingredients were reserved, never debited. Spent FE are not refunded.
        storage.cancel();return true;
    }
    ItemStack item(int slot){return storage.item(slot);}
    boolean setInput(Player p,int slot,ItemStack value){return canInspect(p)&&storage.setInput(slot,value);}
    ItemStack takeOutput(Player p,int amount){return canInspect(p)?storage.takeOutput(amount):ItemStack.EMPTY;}
    public int energy(){return storage.energy();}
    public int progress(){return storage.progress();}
    void releaseInventory(){
        if(level==null||level.isClientSide)return;
        // Detach all real items before spawning any drops; the checkpoint is not inventory.
        for(ItemStack item:storage.drain())net.minecraft.world.Containers.dropItemStack(level,
            worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5,item);
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.saveAdditional(tag,lookup);access.save(tag);storage.save(tag,lookup);
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
        super.loadAdditional(tag,lookup);access.load(tag);storage.load(tag,lookup);
    }
}
