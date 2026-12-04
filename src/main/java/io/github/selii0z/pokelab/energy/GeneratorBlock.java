package io.github.selii0z.pokelab.energy;
import com.mojang.serialization.MapCodec;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class GeneratorBlock extends io.github.selii0z.pokelab.machine.SquareMachineBlock {
    public static final MapCodec<GeneratorBlock> CODEC=simpleCodec(GeneratorBlock::new);
    public static final BooleanProperty ACTIVE=BooleanProperty.create("active");
    public GeneratorBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(ACTIVE,false));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(ACTIVE);}
    @Override protected boolean expands(BlockState state){return true;}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return satellite(state)?null:new GeneratorEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level.isClientSide||satellite(state)?null:createTickerHelper(type,LabContent.GENERATOR_ENTITY.get(),GeneratorEntity::tick);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        BlockPos base=machinePosition(level,pos,state);
        if(base!=null&&player instanceof ServerPlayer server && level.getBlockEntity(base) instanceof GeneratorEntity generator)server.openMenu(generator);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!level.isClientSide&&!state.is(next.getBlock())&&!satellite(state)&&level.getBlockEntity(pos) instanceof GeneratorEntity generator)
            net.minecraft.world.Containers.dropContents(level,pos,generator);
        super.onRemove(state,level,pos,next,moving);
    }
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,net.minecraft.util.RandomSource random){
        if(level.isClientSide && !satellite(state) && state.getValue(ACTIVE) && random.nextInt(5)==0 && level.isEmptyBlock(pos.above())){
            level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,pos.getX()+0.3+random.nextDouble()*0.4,pos.getY()+1.03,pos.getZ()+0.3+random.nextDouble()*0.4,0.0,0.025,0.0);
        }
    }
}
