package io.github.selii0z.pokelab.paleontology;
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

public final class FossilStationBlock extends io.github.selii0z.pokelab.machine.OrientedEntityBlock {
    public static final MapCodec<FossilStationBlock> CODEC=simpleCodec(FossilStationBlock::new);
    public static final BooleanProperty ACTIVE=BooleanProperty.create("active");
    public FossilStationBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(ACTIVE,false));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(ACTIVE);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new FossilStationEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide?null:createTickerHelper(type,LabContent.FOSSIL_STATION_ENTITY.get(),FossilStationEntity::tick);}
    public static boolean allowed(ServerPlayer player){return ResearchData.get(player.serverLevel().getServer()).read(player.getUUID()).unlocked().contains(Technology.PALEONTOLOGY);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer server&&level.getBlockEntity(pos) instanceof FossilStationEntity station)server.openMenu(station);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!state.is(next.getBlock())&&level.getBlockEntity(pos) instanceof FossilStationEntity station)Containers.dropContents(level,pos,station);
        super.onRemove(state,level,pos,next,moving);
    }
}
