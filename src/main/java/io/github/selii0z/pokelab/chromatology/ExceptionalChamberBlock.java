package io.github.selii0z.pokelab.chromatology;

import com.mojang.serialization.MapCodec;
import io.github.selii0z.pokelab.security.MachineSecurity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class ExceptionalChamberBlock extends ExceptionalChamberBlockBase {
    public static final MapCodec<ExceptionalChamberBlock> CODEC=simpleCodec(ExceptionalChamberBlock::new);
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty POWERED=net.minecraft.world.level.block.state.properties.BooleanProperty.create("powered");
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty VISUAL=net.minecraft.world.level.block.state.properties.IntegerProperty.create("visual",0,4);
    public ExceptionalChamberBlock(Properties properties){super(properties);registerDefaultState(defaultBlockState().setValue(POWERED,false).setValue(VISUAL,ExceptionalChamberVisual.OFF));}
    @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block,BlockState> builder){
        super.createBlockStateDefinition(builder);builder.add(POWERED,VISUAL);
    }
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){
        return controller(state)?new ExceptionalChamberEntity(pos,state):null;
    }
    @Override public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level,BlockState state,net.minecraft.world.level.block.entity.BlockEntityType<T> type){
        if(!controller(state))return null;
        return level.isClientSide
            ?createTickerHelper(type,io.github.selii0z.pokelab.LabContent.EXCEPTIONAL_CHAMBER_ENTITY.get(),ExceptionalChamberEntity::clientTick)
            :createTickerHelper(type,io.github.selii0z.pokelab.LabContent.EXCEPTIONAL_CHAMBER_ENTITY.get(),ExceptionalChamberEntity::tick);
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        super.setPlacedBy(level,pos,state,placer,stack);
        if(!level.isClientSide&&complete(level,pos,level.getBlockState(pos))){
            MachineSecurity.placed(level,pos,placer);
            // New chambers have a receive-only energy connection enabled on placement.
            if(level.getBlockEntity(pos) instanceof ExceptionalChamberEntity chamber){
                chamber.security().setExternal(true);
                chamber.setChanged();
            }
        }
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer server){
            BlockPos main=controllerPosition(level,pos,state);
            if(main!=null&&level.getBlockEntity(main) instanceof ExceptionalChamberEntity chamber&&chamber.canInspect(server))
                server.openMenu(chamber);
            else server.sendSystemMessage(Component.translatable("pokelab.exceptional.unavailable"));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState state,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!level.isClientSide&&controller(state)&&(!state.is(next.getBlock())||!controller(next))
                &&level.getBlockEntity(pos) instanceof ExceptionalChamberEntity chamber){
            chamber.releaseInventory();
            if(state.is(next.getBlock()))level.removeBlockEntity(pos);
        }
        super.onRemove(state,level,pos,next,moving);
    }
}
