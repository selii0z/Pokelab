package io.github.selii0z.pokelab.ecology;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.energy.LabEnergyStorage;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class RadarEntity extends BlockEntity implements MenuProvider {
    private final RadarTier tier;
    private final LabEnergyStorage energy;
    private boolean enabled=true;
    // 0 off, 1 powered/no signal, 2 signal. Offsets are relative to the station.
    private int status,species,dx,dz,seconds,band,weather;
    public RadarEntity(BlockPos pos,BlockState state){super(LabContent.RADAR_ENTITY.get(),pos,state);tier=RadarBlock.tier(state);energy=new LabEnergyStorage(tier.capacity,tier.receive,0,this::setChanged);}
    public RadarTier tier(){return tier;}
    public boolean toggle(){enabled=!enabled;status=0;species=dx=dz=seconds=band=weather=0;setChanged();return true;}
    public LabEnergyStorage energy(){return energy;}
    public static void tick(Level level,BlockPos pos,BlockState state,RadarEntity radar){
        if(!(level instanceof ServerLevel server)||Math.floorMod(level.getGameTime(),RadarMath.PERIOD)!=0)return;
        radar.status=0;radar.species=radar.dx=radar.dz=radar.seconds=radar.band=radar.weather=0;
        if(radar.enabled&&radar.energy.consume(radar.tier.cost)){
            radar.status=1;
            radar.weather=server.isThundering()?2:server.isRaining()?1:0;
            if(server.dimension().equals(Level.OVERWORLD)){
                var swarm=SwarmData.get(server).active();
                if(swarm!=null&&!SwarmRules.expired(server.getGameTime(),swarm.end())){
                    long x=(long)swarm.center().getX()-pos.getX(),z=(long)swarm.center().getZ()-pos.getZ();
                    if(radar.tier.within(x,z)){
                        int code=RadarMath.speciesCode(swarm.species());
                        if(code!=0){
                            radar.status=2;radar.species=code;radar.dx=radar.tier.quantize(x);radar.dz=radar.tier.quantize(z);
                            radar.seconds=RadarMath.seconds(swarm.end()-server.getGameTime());radar.band=radar.tier.band(x,z);
                        }
                    }
                }
            }
        }
        boolean active=radar.status!=0;
        if(state.getValue(RadarBlock.ACTIVE)!=active)level.setBlock(pos,state.setValue(RadarBlock.ACTIVE,active),3);
    }
    private int value(int index){return switch(index){
        case 0->RadarTier.lowWord(energy.getEnergyStored());case 1->status;case 2->species;case 3->dx;case 4->dz;case 5->seconds;case 6->band;case 7->weather;case 8->RadarTier.highWord(energy.getEnergyStored());case 9->enabled?1:0;default->0;
    };}
    @Override public Component getDisplayName(){return Component.translatable(getBlockState().getBlock().getDescriptionId());}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inventory,Player player){
        return new RadarMenu(id,inventory,tier,new ContainerData(){
            public int get(int index){return value(index);}
            public void set(int index,int value){}
            public int getCount(){return RadarMenu.FIELDS;}
        },ContainerLevelAccess.create(level,worldPosition),this);
    }
    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.saveAdditional(tag,lookup);tag.putInt("energy",energy.getEnergyStored());tag.putBoolean("enabled",enabled);}
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){super.loadAdditional(tag,lookup);energy.restore(tag.getInt("energy"));enabled=!tag.contains("enabled")||tag.getBoolean("enabled");}
}
