package io.github.selii0z.pokelab.energy;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.*;
import io.github.selii0z.pokelab.research.Technology;
import net.minecraft.commands.*;
import net.minecraft.network.chat.Component;
public final class GroupNamesCommands {
    private GroupNamesCommands(){}
    private static int set(CommandContext<CommandSourceStack> c,String value)throws CommandSyntaxException{
        var player=c.getSource().getPlayerOrException();
        if(player.isSpectator()||!ControllerBlock.allowed(player,Technology.ENGINEERING))throw new SimpleCommandExceptionType(Component.translatable("pokelab.controller.locked")).create();
        int group=IntegerArgumentType.getInteger(c,"group");
        if(!GroupNamesData.get(c.getSource().getServer()).set(player.getUUID(),group,value))throw new SimpleCommandExceptionType(Component.translatable("pokelab.names.invalid",LabNames.LIMIT)).create();
        c.getSource().sendSuccess(()->Component.translatable("pokelab.names.updated"),false);return 1;
    }
    public static LiteralArgumentBuilder<CommandSourceStack> create(){
        return Commands.literal("group_name").then(Commands.argument("group",IntegerArgumentType.integer(1,ProductionGroups.GROUPS))
            .then(Commands.literal("clear").executes(c->set(c,"")))
            .then(Commands.literal("set").then(Commands.argument("name",StringArgumentType.greedyString()).executes(c->set(c,StringArgumentType.getString(c,"name"))))));
    }
}
