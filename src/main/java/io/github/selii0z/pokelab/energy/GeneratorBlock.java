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
        if(base!=null&&player instanceof ServerPlayer server && level.getBlockEntity(base) instanceof GeneratorEntity generator)generator.report(server);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    public static void fuel(PlayerInteractEvent.RightClickBlock event){
        if(event.getHand()!=InteractionHand.MAIN_HAND||event.getEntity().isShiftKeyDown()||!event.getLevel().getBlockState(event.getPos()).is(LabContent.GENERATOR.get()))return;
        var stack=event.getItemStack();if(!stack.is(Items.COAL)&&!stack.is(Items.CHARCOAL))return;
        event.setCancellationResult(InteractionResult.SUCCESS);event.setCanceled(true);
        BlockState clicked=event.getLevel().getBlockState(event.getPos());
        if(!(clicked.getBlock() instanceof GeneratorBlock block))return;
        BlockPos base=block.machinePosition(event.getLevel(),event.getPos(),clicked);
        if(base!=null&&event.getEntity() instanceof ServerPlayer player && event.getLevel().getBlockEntity(base) instanceof GeneratorEntity generator){
            if(generator.ignite()){if(!player.getAbilities().instabuild)stack.shrink(1);}
            else player.sendSystemMessage(Component.translatable("pokelab.generator.busy"));
            generator.report(player);
        }
    }
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,net.minecraft.util.RandomSource random){
        if(level.isClientSide && !satellite(state) && state.getValue(ACTIVE) && random.nextInt(5)==0 && level.isEmptyBlock(pos.above())){
            level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,pos.getX()+0.3+random.nextDouble()*0.4,pos.getY()+1.03,pos.getZ()+0.3+random.nextDouble()*0.4,0.0,0.025,0.0);
        }
    }
}
