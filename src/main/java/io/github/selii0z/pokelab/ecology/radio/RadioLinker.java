package io.github.selii0z.pokelab.ecology.radio;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.ecology.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import java.util.Locale;

/** First select the remote target, then click the receiving radar or relay. */
public final class RadioLinker {
    private RadioLinker(){}
    private static final String PENDING="pokelabRadioTarget";
    private static void message(ServerPlayer player,String key,Object... values){player.sendSystemMessage(Component.translatable("pokelab.radio."+key,values));}
    public static void interact(PlayerInteractEvent.RightClickBlock event){
        if(event.getHand()!=InteractionHand.MAIN_HAND||!event.getItemStack().is(LabContent.RADIO_LINKER.get()))return;
        event.setCancellationResult(InteractionResult.SUCCESS);event.setCanceled(true);
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        if(!player.isAlive()||player.isSpectator())return;
        if(!RadarBlock.allowed(player,RadarTier.MK2)){message(player,"locked");return;}
        var level=player.serverLevel();var pos=event.getPos();
        if(!level.hasChunkAt(pos)||player.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)>64)return;
        var be=level.getBlockEntity(pos);
        RadioEntity node=be instanceof RadioEntity r?r:null;
        RadarEntity radar=be instanceof RadarEntity r?r:null;
        RadioLinks parent=node!=null&&!node.antenna()?node.links():radar!=null&&radar.tier()!=RadarTier.MK1&&RadarBlock.allowed(player,radar.tier())?radar.links():null;
        var stack=event.getItemStack();
        CompoundTag root=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
        if(player.isShiftKeyDown()){
            if(root.contains(PENDING)){root.remove(PENDING);stack.set(DataComponents.CUSTOM_DATA,CustomData.of(root));message(player,"cancelled");}
            else if(parent!=null){parent.clear();be.setChanged();message(player,"cleared");}
            else message(player,"select_target");
            return;
        }
        if(!root.contains(PENDING)){
            if(node==null){message(player,"select_target");return;}
            CompoundTag tag=new CompoundTag();tag.putLong("pos",pos.asLong());tag.putUUID("id",node.links().identity());tag.putString("dimension",level.dimension().location().toString());
            root.put(PENDING,tag);stack.set(DataComponents.CUSTOM_DATA,CustomData.of(root));node.setChanged();message(player,"selected",pos.toShortString());return;
        }
        if(parent==null){message(player,"select_parent");return;}
        CompoundTag tag=root.getCompound(PENDING);
        BlockPos target=BlockPos.of(tag.getLong("pos"));
        if(!tag.hasUUID("id")||!tag.getString("dimension").equals(level.dimension().location().toString())||target.equals(pos)||!RadioRules.within((long)target.getX()-pos.getX(),(long)target.getZ()-pos.getZ(),RadioRules.LINK_RANGE)){
            message(player,"invalid_link");return;
        }
        if(level.hasChunkAt(target)&&(!(level.getBlockEntity(target) instanceof RadioEntity r)||!r.links().identity().equals(tag.getUUID("id")))){message(player,"invalid_link");return;}
        var result=parent.toggle(new RadioLinks.Target(target,tag.getUUID("id")));
        if(result==RadioLinks.Result.FULL){message(player,"full");return;}
        be.setChanged();root.remove(PENDING);stack.set(DataComponents.CUSTOM_DATA,CustomData.of(root));message(player,result.name().toLowerCase(Locale.ROOT));
    }
}
