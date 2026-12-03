package io.github.selii0z.pokelab.ecology;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import io.github.selii0z.pokelab.research.*;
import net.minecraft.commands.*;
import net.minecraft.network.chat.Component;

public final class SwarmCommands {
    private SwarmCommands(){}
    public static LiteralArgumentBuilder<CommandSourceStack> create(){
        var root=Commands.literal("swarm");
        root.then(Commands.literal("status").executes(c->{
            var p=c.getSource().getPlayerOrException();var level=c.getSource().getServer().overworld();
            if(p.serverLevel()!=level){p.sendSystemMessage(Component.translatable("pokelab.swarm.none"));return 0;}
            if(!p.getAbilities().instabuild&&!ResearchData.get(level.getServer()).read(p.getUUID()).unlocked().contains(Technology.ECOLOGY)){
                p.sendSystemMessage(Component.translatable("pokelab.swarm.locked"));return 0;
            }
            int count=0;
            for(var s:SwarmData.get(level).events()){
                if(SwarmRules.expired(level.getGameTime(),s.end())||!SwarmRules.within(p.getBlockX(),p.getBlockZ(),s.center().getX(),s.center().getZ(),512))continue;
                int band=RadarTier.MK1.band((long)s.center().getX()-p.getBlockX(),(long)s.center().getZ()-p.getBlockZ());
                p.sendSystemMessage(Component.translatable("pokelab.swarm.status",s.species(),band,RadarTier.MK1.bandEnd(band),Math.max(0,(s.end()-level.getGameTime()+19)/20)));count++;
            }
            if(count==0)p.sendSystemMessage(Component.translatable("pokelab.swarm.none"));
            return count;
        }));
        root.then(Commands.literal("start").requires(s->s.hasPermission(2)).executes(c->{
            var p=c.getSource().getPlayerOrException();var level=c.getSource().getServer().overworld();
            boolean ok=SwarmManager.startNear(level,p,SwarmData.get(level));
            if(!ok)c.getSource().sendFailure(Component.translatable("pokelab.swarm.start_failed"));
            return ok?1:0;
        }));
        root.then(Commands.literal("stop").requires(s->s.hasPermission(2)).executes(c->{
            var level=c.getSource().getServer().overworld();SwarmData.get(level).stop(level.getGameTime());
            c.getSource().sendSuccess(()->Component.translatable("pokelab.swarm.ended"),true);return 1;
        }));
        root.then(Commands.literal("list").requires(s->s.hasPermission(2)).executes(c->{
            var level=c.getSource().getServer().overworld();var events=SwarmData.get(level).events();
            for(var s:events)c.getSource().sendSuccess(()->Component.literal("#"+s.id()+" "+s.species()+" "+s.center()+" "+s.spawned()+"/"+s.kind().budget+" "+s.kind().name()),false);
            return events.size();
        }));
        root.then(Commands.literal("stop_id").requires(s->s.hasPermission(2)).then(Commands.argument("id",IntegerArgumentType.integer(1,SwarmRules.MAX_ID)).executes(c->{
            var level=c.getSource().getServer().overworld();
            return SwarmData.get(level).stop(IntegerArgumentType.getInteger(c,"id"))?1:0;
        })));
        var auto=Commands.literal("automatic").requires(s->s.hasPermission(2));
        for(boolean enabled:new boolean[]{true,false})auto.then(Commands.literal(enabled?"on":"off").executes(c->{
            var level=c.getSource().getServer().overworld();SwarmData data=SwarmData.get(level);data.automatic(enabled);
            if(enabled)data.schedule(level.getGameTime()+SwarmRules.INTERVAL);
            c.getSource().sendSuccess(()->Component.translatable(enabled?"pokelab.swarm.auto_on":"pokelab.swarm.auto_off"),true);return 1;
        }));
        root.then(auto);return root;
    }
}
