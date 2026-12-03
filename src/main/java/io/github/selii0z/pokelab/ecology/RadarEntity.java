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
import java.util.*;

public final class RadarEntity extends BlockEntity implements MenuProvider {
    private record Signal(int id,int species,int dx,int dz,int seconds,int band){}
    private final RadarTier tier;
    private final LabEnergyStorage energy;
    private boolean enabled=true;
    private int status,weather;
    private List<Signal> signals=List.of();
    public RadarEntity(BlockPos pos,BlockState state){super(LabContent.RADAR_ENTITY.get(),pos,state);tier=RadarBlock.tier(state);energy=new LabEnergyStorage(tier.capacity,tier.receive,0,this::setChanged);}
    public RadarTier tier(){return tier;}
    public boolean toggle(){enabled=!enabled;status=weather=0;signals=List.of();setChanged();return true;}
    public LabEnergyStorage energy(){return energy;}
    public static void tick(Level level,BlockPos pos,BlockState state,RadarEntity radar){
        if(!(level instanceof ServerLevel server)||Math.floorMod(level.getGameTime(),RadarMath.PERIOD)!=0)return;
        radar.status=radar.weather=0;radar.signals=List.of();
        if(radar.enabled&&radar.energy.consume(radar.tier.cost)){
            radar.status=1;radar.weather=server.isThundering()?2:server.isRaining()?1:0;
            if(server.dimension().equals(Level.OVERWORLD)){
                List<Signal> found=new ArrayList<>();
                for(var swarm:SwarmData.get(server).events()){
                    if(SwarmRules.expired(server.getGameTime(),swarm.end()))continue;
                    long x=(long)swarm.center().getX()-pos.getX(),z=(long)swarm.center().getZ()-pos.getZ();
                    int code=RadarMath.speciesCode(swarm.species());
                    if(code!=0&&radar.tier.within(x,z))found.add(new Signal(swarm.id(),code,radar.tier.quantize(x),radar.tier.quantize(z),RadarMath.seconds(swarm.end()-server.getGameTime()),radar.tier.band(x,z)));
                }
                found.sort(Comparator.comparingInt(Signal::id));radar.signals=List.copyOf(found);
                if(!found.isEmpty())radar.status=2;
            }
        }
        boolean active=radar.status!=0;
        if(state.getValue(RadarBlock.ACTIVE)!=active)level.setBlock(pos,state.setValue(RadarBlock.ACTIVE,active),3);
    }
    private int value(int index){
        if(index< RadarMenu.BASE)return switch(index){
            case 0->RadarTier.lowWord(energy.getEnergyStored());case 1->RadarTier.highWord(energy.getEnergyStored());case 2->status;case 3->weather;case 4->enabled?1:0;case 5->signals.size();default->0;
        };
        int n=(index-RadarMenu.BASE)/RadarMenu.STRIDE;
        if(n>=signals.size())return 0;
        Signal s=signals.get(n);
        return switch((index-RadarMenu.BASE)%RadarMenu.STRIDE){case 0->s.id;case 1->s.species;case 2->s.dx;case 3->s.dz;case 4->s.seconds;case 5->s.band;default->0;};
    }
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
