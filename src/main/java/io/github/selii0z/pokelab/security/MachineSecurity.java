package io.github.selii0z.pokelab.security;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.*;
import net.minecraft.commands.*;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.level.BlockEvent;
public final class MachineSecurity {
    private MachineSecurity(){}
    private static final SimpleCommandExceptionType INVALID=new SimpleCommandExceptionType(Component.literal("Machine invalide ou trop éloignée / Invalid machine or too far")),DENIED=new SimpleCommandExceptionType(Component.literal("Accès refusé / Access denied"));
    public static void placed(Level level,BlockPos pos,LivingEntity placer){
        if(!level.isClientSide&&placer instanceof ServerPlayer player&&level.getBlockEntity(pos) instanceof SecuredMachine machine&&machine.security().assign(player.getUUID())){machine.security().record(player,MachineAudit.Kind.ASSIGN,player.getGameProfile().getName());level.getBlockEntity(pos).setChanged();}
    }
    public static void open(ServerPlayer player,BlockEntity block){
        if(block instanceof SecuredMachine secure&&secure.security().accesses(player)&&block instanceof net.minecraft.world.MenuProvider provider&&player.isAlive()&&!player.isSpectator())player.openMenu(provider);
        else player.sendSystemMessage(Component.literal("Accès refusé / Access denied"));
    }
    public static void breakBlock(BlockEvent.BreakEvent event){
        // Experimental chamber: dismantle from the controller, never from a shell cell.
        var state=event.getState();
        if(state.getBlock() instanceof io.github.selii0z.pokelab.chromatology.ExceptionalChamberBlock block
                &&!io.github.selii0z.pokelab.chromatology.ExceptionalChamberBlockBase.compact(state)){
            if(!io.github.selii0z.pokelab.chromatology.ExceptionalChamberBlockBase.controller(state)){
                // An administrator can remove an orphan only when no matching controller exists.
                if(event.getPlayer().hasPermissions(2)&&event.getLevel() instanceof Level level
                    &&block.controllerPosition(level,event.getPos(),state)==null)return;
                event.setCanceled(true);
                event.getPlayer().sendSystemMessage(Component.translatable("pokelab.exceptional.break_controller"));
                return;
            }
            if(!(event.getLevel().getBlockEntity(event.getPos()) instanceof SecuredMachine)&&!event.getPlayer().hasPermissions(2)){
                event.setCanceled(true);event.getPlayer().sendSystemMessage(Component.literal("Accès refusé / Access denied"));return;
            }
        }
        if(event.getLevel().getBlockEntity(event.getPos()) instanceof SecuredMachine secure&&!secure.security().canBreak(event.getPlayer())){
            event.setCanceled(true);event.getPlayer().sendSystemMessage(Component.literal("Accès refusé / Access denied"));
        }
    }
    private record Target(ServerPlayer actor,BlockEntity block,MachineAccess access){
        void manage() throws CommandSyntaxException{if(access.owner()==null||!access.manages(actor))throw DENIED.create();}
        int changed(CommandContext<CommandSourceStack> c){block.setChanged();c.getSource().sendSuccess(()->Component.literal("Permissions mises à jour / Permissions updated"),false);return 1;}
    }
    private static Target target(CommandContext<CommandSourceStack> c) throws CommandSyntaxException{
        var player=c.getSource().getPlayerOrException();var pos=BlockPosArgument.getBlockPos(c,"pos");var level=player.serverLevel();
        if(!player.isAlive()||player.isSpectator()||!level.hasChunkAt(pos)||player.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)>64)throw INVALID.create();
        var be=level.getBlockEntity(pos);if(!(be instanceof SecuredMachine secure))throw INVALID.create();return new Target(player,be,secure.security());
    }
    public static LiteralArgumentBuilder<CommandSourceStack> command(){
        var pos=Commands.argument("pos",BlockPosArgument.blockPos());
        pos.then(Commands.literal("name")
            .then(Commands.literal("clear").executes(c->{var t=target(c);t.manage();t.access().setLabel("");t.access().record(t.actor(),MachineAudit.Kind.NAME,"");return t.changed(c);}))
            .then(Commands.literal("set").then(Commands.argument("label",com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(c->{
                var t=target(c);t.manage();if(!t.access().setLabel(com.mojang.brigadier.arguments.StringArgumentType.getString(c,"label")))throw new SimpleCommandExceptionType(Component.translatable("pokelab.names.invalid",io.github.selii0z.pokelab.energy.LabNames.LIMIT)).create();t.access().record(t.actor(),MachineAudit.Kind.NAME,t.access().label());return t.changed(c);
            }))));
        pos.then(Commands.literal("status").executes(c->{
            var t=target(c);var a=t.access();if(!a.accesses(t.actor()))throw DENIED.create();
            c.getSource().sendSuccess(()->Component.literal("Name: "+a.label()+" | Owner: "+a.owner()+" | Shared: "+a.shared()+" | Pipes: "+a.external()),false);
            if(a.manages(t.actor()))for(var id:a.trusted())c.getSource().sendSuccess(()->Component.literal("Trusted: "+id),false);return 1;
        }));
        pos.then(Commands.literal("assign").requires(s->s.hasPermission(2)).then(Commands.argument("player",EntityArgument.player()).executes(c->{var t=target(c);if(!t.actor().hasPermissions(2)||!t.access().assign(EntityArgument.getPlayer(c,"player").getUUID()))throw DENIED.create();t.access().record(t.actor(),MachineAudit.Kind.ASSIGN,EntityArgument.getPlayer(c,"player").getGameProfile().getName());return t.changed(c);})));
        for(boolean v:new boolean[]{false,true}){
            pos.then(Commands.literal(v?"public":"private").executes(c->{var t=target(c);t.manage();t.access().setShared(v);t.access().record(t.actor(),MachineAudit.Kind.ACCESS,v?"1":"0");return t.changed(c);}));
            pos.then(Commands.literal(v?"pipes_on":"pipes_off").executes(c->{var t=target(c);t.manage();t.access().setExternal(v);t.access().record(t.actor(),MachineAudit.Kind.PIPES,v?"1":"0");return t.changed(c);}));
        }
        pos.then(Commands.literal("trust").then(Commands.argument("player",EntityArgument.player()).executes(c->{var t=target(c);t.manage();if(!t.access().trust(EntityArgument.getPlayer(c,"player").getUUID()))throw INVALID.create();t.access().record(t.actor(),MachineAudit.Kind.GRANT,EntityArgument.getPlayer(c,"player").getGameProfile().getName());return t.changed(c);})));
        pos.then(Commands.literal("revoke").then(Commands.argument("uuid",UuidArgument.uuid()).executes(c->{var t=target(c);t.manage();if(!t.access().revoke(UuidArgument.getUuid(c,"uuid")))throw INVALID.create();t.access().record(t.actor(),MachineAudit.Kind.REVOKE,UuidArgument.getUuid(c,"uuid").toString());return t.changed(c);})));
        return Commands.literal("machine").then(pos);
    }
}
