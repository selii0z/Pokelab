package io.github.selii0z.pokelab.incubation;
import io.github.selii0z.pokelab.LabContent;
import io.github.selii0z.pokelab.research.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Read-only, server-authoritative diagnostic; no encrypted properties, mutation or repeatable XP. */
public final class EmbryoScanner {
    private EmbryoScanner(){}
    public static void scan(PlayerInteractEvent.RightClickItem event){
        if(event.getHand()!=InteractionHand.MAIN_HAND||!event.getItemStack().is(LabContent.EMBRYO_SCANNER.get()))return;
        event.setCancellationResult(InteractionResult.SUCCESS);event.setCanceled(true);
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        if(player.getCooldowns().isOnCooldown(LabContent.EMBRYO_SCANNER.get()))return;
        player.getCooldowns().addCooldown(LabContent.EMBRYO_SCANNER.get(),20);
        var profile=ResearchData.get(player.serverLevel().getServer()).read(player.getUUID());
        if(!profile.unlocked().contains(Technology.EMBRYO_SCAN)&&!player.getAbilities().instabuild){
            player.sendSystemMessage(Component.translatable("pokelab.embryo.locked"));return;
        }
        var egg=player.getOffhandItem();int remaining=EggTimer.remaining(egg);
        if(remaining<0){player.sendSystemMessage(Component.translatable("pokelab.embryo.invalid"));return;}
        player.sendSystemMessage(Component.translatable("pokelab.embryo.title",egg.getHoverName()));
        player.sendSystemMessage(Component.translatable("pokelab.embryo.timer",EmbryoReport.seconds(remaining)));
        player.sendSystemMessage(Component.translatable(remaining==0?"pokelab.embryo.ready":"pokelab.embryo.developing"));
        player.sendSystemMessage(Component.translatable("pokelab.embryo.read_only"));
    }
}
