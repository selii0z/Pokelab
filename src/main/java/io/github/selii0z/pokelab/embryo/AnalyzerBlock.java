package io.github.selii0z.pokelab.embryo;
import com.mojang.serialization.MapCodec;
import io.github.selii0z.pokelab.machine.LabVisuals;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.research.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class AnalyzerBlock extends io.github.selii0z.pokelab.machine.WideMachineBlock {
    public static final MapCodec<AnalyzerBlock> CODEC=simpleCodec(AnalyzerBlock::new);
    public static final BooleanProperty ACTIVE=BooleanProperty.create("active");
    public static final IntegerProperty PHASE=IntegerProperty.create("phase",0,3);
    public AnalyzerBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(ACTIVE,false).setValue(PHASE,0));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(ACTIVE,PHASE);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return upper(state)?null:new AnalyzerEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level.isClientSide||upper(state)?null:createTickerHelper(type,LabContent.ANALYZER_ENTITY.get(),AnalyzerEntity::tick);
    }
    public static boolean allowed(ServerPlayer p){return p.getAbilities().instabuild||ResearchData.get(p.serverLevel().getServer()).read(p.getUUID()).unlocked().contains(Technology.EMBRYO_SCAN);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        BlockPos base=machinePosition(level,pos,state);
        if(base!=null&&player instanceof ServerPlayer server&&level.getBlockEntity(base) instanceof AnalyzerEntity analyzer){
            // Always allow retrieval of stored eggs, but analysis/report access requires technology.
            server.openMenu(analyzer);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moving){
        if(!upper(state)&&!state.is(replacement.getBlock())&&!level.isClientSide&&level.getBlockEntity(pos) instanceof AnalyzerEntity analyzer)Containers.dropContents(level,pos,analyzer);
        super.onRemove(state,level,pos,replacement,moving);
    }
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,net.minecraft.util.RandomSource random){
        if(!upper(state)&&state.getValue(ACTIVE))LabVisuals.front(level,pos,state.getValue(FACING),random,LabVisuals.Style.INCUBATION);
    }
}
