package io.github.selii0z.pokelab.energy;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;

public final class GeneratorEntity extends BlockEntity {
    public static final int CAPACITY=20000, RATE=40, BURN_TICKS=800, OUTPUT=80;
    private final LabEnergyStorage energy=new LabEnergyStorage(CAPACITY,0,OUTPUT,this::setChanged);
    private int burn;
    public GeneratorEntity(BlockPos pos,BlockState state){super(LabContent.GENERATOR_ENTITY.get(),pos,state);}
    public LabEnergyStorage energy(){return energy;}
    public boolean ignite(){if(burn>0)return false;burn=BURN_TICKS;setChanged();return true;}
    public void report(ServerPlayer player){player.sendSystemMessage(Component.translatable("pokelab.generator.status",energy.getEnergyStored(),CAPACITY,burn));}
    public static void tick(Level level,BlockPos pos,BlockState state,GeneratorEntity machine){
        if(level.isClientSide)return;
        // Pause fuel consumption when the buffer is full. Generate only whole ticks.
        boolean active=machine.burn>0 && CAPACITY-machine.energy.getEnergyStored()>=RATE;
        if(active){machine.energy.generate(RATE);machine.burn--;machine.setChanged();}
        int remaining=Math.min(OUTPUT,machine.energy.getEnergyStored());
        // Rotate first direction to avoid permanently favoring one consumer.
        Direction[] dirs=Direction.values();int start=(int)Math.floorMod(level.getGameTime(),(long)dirs.length);
        for(int i=0;i<dirs.length && remaining>0;i++){
            Direction dir=dirs[(start+i)%dirs.length];BlockPos neighbor=pos.relative(dir);
            if(!level.hasChunkAt(neighbor))continue;
            var target=level.getCapability(Capabilities.EnergyStorage.BLOCK,neighbor,dir.getOpposite());
            if(target==null||!target.canReceive())continue;
            int sent=Math.max(0,Math.min(remaining,target.receiveEnergy(remaining,false)));
            machine.energy.extractEnergy(sent,false);remaining-=sent;
        }
        if(state.getValue(GeneratorBlock.ACTIVE)!=active)level.setBlock(pos,state.setValue(GeneratorBlock.ACTIVE,active),3);
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);tag.putInt("energy",energy.getEnergyStored());tag.putInt("burn",burn);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);energy.restore(tag.getInt("energy"));burn=Math.max(0,Math.min(BURN_TICKS,tag.getInt("burn")));}
}
