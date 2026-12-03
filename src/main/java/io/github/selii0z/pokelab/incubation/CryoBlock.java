package io.github.selii0z.pokelab.incubation;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class CryoBlock extends io.github.selii0z.pokelab.machine.TallMachineBlock {
    public static final MapCodec<CryoBlock> CODEC=simpleCodec(CryoBlock::new);
    public CryoBlock(Properties p){super(p);}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return upper(state)?null:new CryoEntity(pos,state);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        BlockPos base=machinePosition(level,pos,state);
        if(base!=null&&player instanceof ServerPlayer server&&level.getBlockEntity(base) instanceof CryoEntity storage)server.openMenu(storage);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moving){
        if(!upper(state)&&!state.is(replacement.getBlock())&&!level.isClientSide&&level.getBlockEntity(pos) instanceof CryoEntity storage)Containers.dropContents(level,pos,storage);
        super.onRemove(state,level,pos,replacement,moving);
    }
}
