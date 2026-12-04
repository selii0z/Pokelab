package io.github.selii0z.pokelab.ecology.radio;
import com.mojang.serialization.MapCodec;
import io.github.selii0z.pokelab.LabContent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class RadioBlock extends io.github.selii0z.pokelab.machine.OrientedEntityBlock {
    public static final MapCodec<RadioBlock> CODEC=simpleCodec(RadioBlock::new);
    public static final BooleanProperty ACTIVE=BooleanProperty.create("active");
    public RadioBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(ACTIVE,false));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(ACTIVE);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new RadioEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){return level.isClientSide?null:createTickerHelper(type,LabContent.RADIO_ENTITY.get(),RadioEntity::tick);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer server&&level.getBlockEntity(pos) instanceof RadioEntity radio)
            server.sendSystemMessage(Component.translatable("pokelab.radio.status",radio.energy().getEnergyStored(),radio.links().targets().size(),Component.translatable(radio.online(level.getGameTime())?"pokelab.radio.online":"pokelab.radio.offline")));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
