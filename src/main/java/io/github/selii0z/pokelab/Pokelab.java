package io.github.selii0z.pokelab;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import io.github.selii0z.pokelab.research.*;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
@Mod("pokelab")
public final class Pokelab {
    public Pokelab(net.neoforged.bus.api.IEventBus modBus,net.neoforged.fml.ModContainer container){ io.github.selii0z.pokelab.sound.LabSounds.register(modBus); container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT,io.github.selii0z.pokelab.sound.AudioConfig.SPEC); container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER,io.github.selii0z.pokelab.chromatology.ExceptionalChamberConfig.SPEC,"pokelab-crystallization-server.toml"); LabContent.register(modBus); NeoForge.EVENT_BUS.addListener(io.github.selii0z.pokelab.security.MachineSecurity::breakBlock); NeoForge.EVENT_BUS.addListener(io.github.selii0z.pokelab.ecology.radio.RadioLinker::interact); NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,io.github.selii0z.pokelab.embryo.EggPrivacy::tooltip); NeoForge.EVENT_BUS.addListener(io.github.selii0z.pokelab.embryo.EggPrivacy::serverStarted); NeoForge.EVENT_BUS.addListener(this::registerCommands); NeoForge.EVENT_BUS.addListener(io.github.selii0z.pokelab.ecology.SwarmManager::tick); NeoForge.EVENT_BUS.addListener(LabContent::scan); NeoForge.EVENT_BUS.addListener(LabContent::openTablet); NeoForge.EVENT_BUS.addListener(LabContent::openStation); NeoForge.EVENT_BUS.addListener(io.github.selii0z.pokelab.energy.GeneratorBlock::fuel); }
    private void registerCommands(RegisterCommandsEvent event){
        var root=Commands.literal("pokelab");
        root.then(Commands.literal("profile").executes(c->{
            var p=c.getSource().getPlayerOrException();var r=ResearchData.get(c.getSource().getServer()).read(p.getUUID());
            c.getSource().sendSuccess(()->Component.translatable("pokelab.profile",r.level(),r.xp(),r.points()),false);return 1;
        }));
        root.then(Commands.literal("research").executes(c->{
            var p=c.getSource().getPlayerOrException();var r=ResearchData.get(c.getSource().getServer()).read(p.getUUID());
            for(Technology t:Technology.values()) c.getSource().sendSuccess(()->Component.translatable("pokelab.research.line",t.name(),t.cost,t.minXp,Component.translatable(r.unlocked().contains(t)?"pokelab.known":"pokelab.locked")),false);
            return 1;
        }));
        var unlock=Commands.literal("unlock");
        for(Technology t:Technology.values())unlock.then(Commands.literal(t.name().toLowerCase(java.util.Locale.ROOT)).executes(c->{
            var p=c.getSource().getPlayerOrException();var result=ResearchData.get(c.getSource().getServer()).unlock(p.getUUID(),t);
            c.getSource().sendSuccess(()->Component.translatable("pokelab.unlock."+result.name().toLowerCase(java.util.Locale.ROOT),t.name()),false);
            return result==ResearchProfile.Result.UNLOCKED?1:0;
        }));
        root.then(unlock);
        root.then(Commands.literal("test_award").requires(s->s.hasPermission(2)).then(Commands.argument("player",EntityArgument.player()).then(Commands.argument("points",IntegerArgumentType.integer(1,100000)).executes(c->{
            var p=EntityArgument.getPlayer(c,"player");int amount=IntegerArgumentType.getInteger(c,"points");
            ResearchData.get(c.getSource().getServer()).award(p.getUUID(),amount);
            c.getSource().sendSuccess(()->Component.translatable("pokelab.test_award",amount,p.getDisplayName()),true);return 1;
        }))));
        root.then(io.github.selii0z.pokelab.ecology.SwarmCommands.create());
        root.then(io.github.selii0z.pokelab.embryo.EggPrivacy.command());
        root.then(io.github.selii0z.pokelab.genetics.GeneticCommands.create());
        root.then(io.github.selii0z.pokelab.security.MachineSecurity.command());
        root.then(io.github.selii0z.pokelab.energy.GroupNamesCommands.create());
        event.getDispatcher().register(root);
    }
}
