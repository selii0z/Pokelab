package io.github.selii0z.pokelab.ecology.radio;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.energy.LabEnergyStorage;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class RadioEntity extends BlockEntity {
    private final RadioLinks links=new RadioLinks();
    private final LabEnergyStorage energy=new LabEnergyStorage(RadioRules.CAPACITY,80,0,this::setChanged);
    private final boolean antenna;
    private long paidUntil=-1;
    public RadioEntity(BlockPos pos,BlockState state){super(LabContent.RADIO_ENTITY.get(),pos,state);antenna=state.is(LabContent.ANTENNA.get());}
    public boolean antenna(){return antenna;}
    public RadioLinks links(){return links;}
    public LabEnergyStorage energy(){return energy;}
    public boolean online(long now){return !isRemoved()&&RadioRules.online(now,paidUntil);}
    public static void tick(Level level,BlockPos pos,BlockState state,RadioEntity radio){
        if(level.isClientSide||Math.floorMod(level.getGameTime(),RadioRules.PERIOD)!=0)return;
        long now=level.getGameTime();boolean active=radio.energy.consume(radio.antenna?RadioRules.ANTENNA_COST:RadioRules.RELAY_COST);
        radio.paidUntil=active?now+RadioRules.PERIOD:-1;
        if(state.getValue(RadioBlock.ACTIVE)!=active)level.setBlock(pos,state.setValue(RadioBlock.ACTIVE,active),3);
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);tag.putInt("energy",energy.getEnergyStored());links.save(tag);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);energy.restore(tag.getInt("energy"));links.load(tag);paidUntil=-1;}
}
