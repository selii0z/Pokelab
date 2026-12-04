package io.github.selii0z.pokelab.ecology;
import com.mojang.serialization.MapCodec;
import io.github.selii0z.pokelab.machine.LabVisuals;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.research.*;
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

public final class RadarBlock extends io.github.selii0z.pokelab.machine.CubeMachineBlock {
    public static final MapCodec<RadarBlock> CODEC=simpleCodec(RadarBlock::new);
    public static final BooleanProperty ACTIVE=BooleanProperty.create("active");
    public RadarBlock(Properties p){super(p);registerDefaultState(defaultBlockState().setValue(ACTIVE,false));}
    @Override protected MapCodec<? extends BaseEntityBlock> codec(){return CODEC;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){super.createBlockStateDefinition(b);b.add(ACTIVE);}
    @Override protected boolean expands(BlockState state){return state.is(LabContent.RADAR_3.get());}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return satellite(state)?null:new RadarEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level.isClientSide||satellite(state)?null:createTickerHelper(type,LabContent.RADAR_ENTITY.get(),RadarEntity::tick);
    }
    public static RadarTier tier(BlockState state){
        return state.is(LabContent.RADAR_3.get())?RadarTier.MK3:state.is(LabContent.RADAR_2.get())?RadarTier.MK2:RadarTier.MK1;
    }
    public static Technology technology(RadarTier tier){return switch(tier){case MK1->Technology.RADAR_I;case MK2->Technology.RADAR_II;case MK3->Technology.RADAR_III;};}
    public static boolean allowed(ServerPlayer player,RadarTier tier){return player.getAbilities().instabuild||ResearchData.get(player.serverLevel().getServer()).read(player.getUUID()).unlocked().contains(technology(tier));}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        BlockPos base=machinePosition(level,pos,state);
        if(base!=null&&player instanceof ServerPlayer server&&level.getBlockEntity(base) instanceof RadarEntity radar){
            if(allowed(server,radar.tier()))server.openMenu(radar);
            else server.sendSystemMessage(Component.translatable("pokelab.radar.locked_tier",technology(radar.tier()).name()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,net.minecraft.util.RandomSource random){
        if((state.getValue(PART)==0||state.getValue(PART)==5)&&state.getValue(ACTIVE))LabVisuals.above(level,pos,1,random,LabVisuals.Style.ECOLOGY);
    }
}
