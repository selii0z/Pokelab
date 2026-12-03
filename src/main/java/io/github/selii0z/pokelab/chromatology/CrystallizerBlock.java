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

public final class CrystallizerBlock extends BaseEntityBlock {
    public static final MapCodec<CrystallizerBlock> CODEC=simpleCodec(CrystallizerBlock::new);
    public static final BooleanProperty ACTIVE=BooleanProperty.create("active");
    public CrystallizerBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(ACTIVE,false));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(ACTIVE);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new CrystallizerEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide?null:createTickerHelper(type,LabContent.CRYSTALLIZER_ENTITY.get(),CrystallizerEntity::tick);}
    public static boolean allowed(ServerPlayer player){var known=ResearchData.get(player.serverLevel().getServer()).read(player.getUUID()).unlocked();return known.contains(Technology.BIOCHEMISTRY)&&known.contains(Technology.CHROMATOLOGY);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer server&&level.getBlockEntity(pos) instanceof CrystallizerEntity station)server.openMenu(station);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!level.isClientSide&&!state.is(next.getBlock())&&level.getBlockEntity(pos) instanceof CrystallizerEntity station)Containers.dropContents(level,pos,station);
        super.onRemove(state,level,pos,next,moving);
    }
}
