package io.github.selii0z.pokelab.energy;
import com.mojang.serialization.MapCodec;
import io.github.selii0z.pokelab.research.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class ControllerBlock extends io.github.selii0z.pokelab.machine.OrientedPlainBlock {
    public static final MapCodec<ControllerBlock> CODEC=simpleCodec(ControllerBlock::new);
    public ControllerBlock(Properties p){super(p);}
    @Override protected MapCodec<? extends Block> codec(){return CODEC;}
    public static boolean allowed(ServerPlayer player,Technology tech){return ResearchData.get(player.serverLevel().getServer()).read(player.getUUID()).unlocked().contains(tech);}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer p){
            if(allowed(p,Technology.ENGINEERING))p.openMenu(new SimpleMenuProvider((id,inv,viewer)->new ControllerMenu(id,inv,p,ContainerLevelAccess.create(level,pos)),Component.translatable("block.pokelab.lab_controller")));
            else p.sendSystemMessage(Component.translatable("pokelab.controller.locked"));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
