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
public final class ExceptionalChamberEntity extends BlockEntity implements SecuredMachine {
    private final MachineAccess access=new MachineAccess();
    private final ExceptionalChamberStorage storage=new ExceptionalChamberStorage(this::setChanged);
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
