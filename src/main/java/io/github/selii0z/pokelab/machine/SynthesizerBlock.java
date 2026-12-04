package io.github.selii0z.pokelab.machine;
import com.mojang.serialization.MapCodec;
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
import net.minecraft.world.phys.BlockHitResult;

public final class SynthesizerBlock extends io.github.selii0z.pokelab.machine.OrientedEntityBlock {
    public static final MapCodec<SynthesizerBlock> CODEC=simpleCodec(SynthesizerBlock::new);
    public static final BooleanProperty ACTIVE=BooleanProperty.create("active");
    public SynthesizerBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(ACTIVE,false));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(ACTIVE);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new SynthesizerEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level.isClientSide?null:createTickerHelper(type,LabContent.SYNTHESIZER_ENTITY.get(),SynthesizerEntity::tick);
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,net.minecraft.world.entity.LivingEntity placer,net.minecraft.world.item.ItemStack stack){
        super.setPlacedBy(level,pos,state,placer,stack);io.github.selii0z.pokelab.security.MachineSecurity.placed(level,pos,placer);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof SynthesizerEntity machine){
            // Opening always remains possible, so a previously loaded machine can be emptied.
            io.github.selii0z.pokelab.security.MachineSecurity.open(server,machine);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moving){
        if(!state.is(replacement.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof SynthesizerEntity machine){
            Containers.dropContents(level,pos,machine);level.updateNeighbourForOutputSignal(pos,this);
        }
        super.onRemove(state,level,pos,replacement,moving);
    }
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,net.minecraft.util.RandomSource random){
        if(level.isClientSide && state.getValue(ACTIVE) && random.nextInt(5)==0 && level.isEmptyBlock(pos.above())){
            level.addParticle(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,pos.getX()+0.3+random.nextDouble()*0.4,pos.getY()+1.03,pos.getZ()+0.3+random.nextDouble()*0.4,0.0,0.025,0.0);
        }
    }
}
