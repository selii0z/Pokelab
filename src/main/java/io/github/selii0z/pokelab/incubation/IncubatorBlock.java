package io.github.selii0z.pokelab.incubation;
import com.mojang.serialization.MapCodec;
import io.github.selii0z.pokelab.machine.LabVisuals;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class IncubatorBlock extends io.github.selii0z.pokelab.machine.SquareMachineBlock {
    public static final MapCodec<IncubatorBlock> CODEC=simpleCodec(IncubatorBlock::new);
    public static final BooleanProperty ACTIVE=BooleanProperty.create("active"),OCCUPIED=BooleanProperty.create("occupied");
    public IncubatorBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(ACTIVE,false).setValue(OCCUPIED,false));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(ACTIVE,OCCUPIED);}
    @Override protected boolean expands(BlockState state){return state.is(LabContent.INCUBATOR_3.get());}
    @Override protected boolean verticalPlacement(BlockState state){return expands(state);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return satellite(state)?null:new IncubatorEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level.isClientSide||satellite(state)?null:createTickerHelper(type,LabContent.INCUBATOR_ENTITY.get(),IncubatorEntity::tick);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        BlockPos base=machinePosition(level,pos,state);
        if(base!=null&&player instanceof ServerPlayer server&&level.getBlockEntity(base) instanceof IncubatorEntity machine)server.openMenu(machine);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moving){
        if(!satellite(state)&&!state.is(replacement.getBlock())&&!level.isClientSide&&level.getBlockEntity(pos) instanceof IncubatorEntity machine)Containers.dropContents(level,pos,machine);
        super.onRemove(state,level,pos,replacement,moving);
    }
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,net.minecraft.util.RandomSource random){
        if(!satellite(state)&&state.getValue(ACTIVE))LabVisuals.front(level,pos,state.getValue(FACING),random,LabVisuals.Style.INCUBATION);
    }
}
