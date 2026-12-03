package io.github.selii0z.pokelab.chromatology;
import com.mojang.serialization.MapCodec;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.research.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class CrystallizerBlock extends io.github.selii0z.pokelab.machine.CubeMachineBlock {
    public static final MapCodec<CrystallizerBlock> CODEC=simpleCodec(CrystallizerBlock::new);
    public static final BooleanProperty ACTIVE=BooleanProperty.create("active");
    public CrystallizerBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(ACTIVE,false));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(ACTIVE);}
    @Override protected boolean expands(BlockState state){return true;}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return satellite(state)?null:new CrystallizerEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide||satellite(state)?null:createTickerHelper(type,LabContent.CRYSTALLIZER_ENTITY.get(),CrystallizerEntity::tick);}
    public static boolean allowed(ServerPlayer player){var known=ResearchData.get(player.serverLevel().getServer()).read(player.getUUID()).unlocked();return known.contains(Technology.BIOCHEMISTRY)&&known.contains(Technology.CHROMATOLOGY);}
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,net.minecraft.world.entity.LivingEntity placer,net.minecraft.world.item.ItemStack stack){
        super.setPlacedBy(level,pos,state,placer,stack);io.github.selii0z.pokelab.security.MachineSecurity.placed(level,pos,placer);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        BlockPos base=machinePosition(level,pos,state);
        if(base!=null&&player instanceof ServerPlayer server&&level.getBlockEntity(base) instanceof CrystallizerEntity station)io.github.selii0z.pokelab.security.MachineSecurity.open(server,station);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!satellite(state)&&!level.isClientSide&&!state.is(next.getBlock())&&level.getBlockEntity(pos) instanceof CrystallizerEntity station)Containers.dropContents(level,pos,station);
        super.onRemove(state,level,pos,next,moving);
    }
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,net.minecraft.util.RandomSource random){
        if(level.isClientSide && (state.getValue(PART)==0||state.getValue(PART)==5) && state.getValue(ACTIVE) && random.nextInt(5)==0 && level.isEmptyBlock(pos.above())){
            level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD,pos.getX()+0.3+random.nextDouble()*0.4,pos.getY()+1.03,pos.getZ()+0.3+random.nextDouble()*0.4,0.0,0.025,0.0);
        }
    }
}
