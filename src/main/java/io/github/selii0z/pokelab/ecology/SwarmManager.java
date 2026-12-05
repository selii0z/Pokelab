package io.github.selii0z.pokelab.ecology;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.ParticleTypes;
import com.mojang.logging.LogUtils;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import java.util.*;

public final class SwarmManager {
    private static final Logger LOG=LogUtils.getLogger();
    private SwarmManager(){}
    public static void tick(ServerTickEvent.Post event){
        ServerLevel level=event.getServer().overworld();
        long now=level.getGameTime();if(now%20!=0)return;
        SwarmData data=SwarmData.get(level);
        for(var swarm:data.events()){
            if(SwarmRules.expired(now,swarm.end())){
                data.expire(swarm.id());announce(level,"pokelab.swarm.ended");continue;
            }
            // Count only nearby, loaded, wild members of this exact event.
            // No forced chunk loading and no persistent or captive Pokemon are removed.
            if(!level.hasChunkAt(swarm.center())||!nearPlayer(level,swarm.center(),96)){
                data.observe(swarm.id(),-1);continue;
            }
            var members=members(level,swarm);
            int present=members.size();
            if(now%40==0)for(var member:members)
                if(nearPlayer(level,member.blockPosition(),32))
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER,member.getX(),member.getY()+member.getBbHeight()+.15,member.getZ(),1,.12,.08,.12,0);
            int limit=SwarmRules.waveLimit(swarm.kind(),swarm.spawned(),present);
            if(now>=swarm.nextWave()&&limit>0){
                int spawned=0;
                for(int i=0;i<limit;i++)if(spawn(level,swarm))spawned++;
                data.wave(swarm.id(),now,spawned);
                present+=spawned;
            }
            data.observe(swarm.id(),present);
        }
        if(!data.automatic()||data.full())return;
        if(data.nextEvent()==0){data.schedule(now+SwarmRules.INTERVAL);return;}
        if(now<data.nextEvent())return;
        List<ServerPlayer> players=new ArrayList<>(level.players());
        Collections.shuffle(players);
        for(int i=0;i<Math.min(8,players.size());i++)if(startNear(level,players.get(i),data))return;
        data.schedule(now+SwarmRules.RETRY);
    }
    public static String biome(ServerLevel level,BlockPos pos){return level.getBiome(pos).unwrapKey().map(k->k.location().toString()).orElse("");}
    private static boolean eligible(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative();}
    public static boolean startNear(ServerLevel level,ServerPlayer player,SwarmData data){
        if(data.full()||player.serverLevel()!=level||!eligible(player))return false;
        long day=Math.floorMod(level.getDayTime(),24000L);
        int roll=level.random.nextInt(1000);
        for(int attempt=0;attempt<12;attempt++){
            int dx=level.random.nextInt(129)-64,dz=level.random.nextInt(129)-64;
            int distance=dx*dx+dz*dz;if(distance<24*24||distance>64*64)continue;
            BlockPos center=surface(level,player.blockPosition().offset(dx,0,dz));
            if(center==null||!data.separated(center))continue;
            String biome=biome(level,center);
            var pool=SwarmRules.choose(biome,level.isRaining(),level.isThundering(),day>=13000&&day<23000,SwarmRules.fullMoon(level.getDayTime()),roll);
            if(pool.species().isEmpty())continue;
            String species=pool.species().get(level.random.nextInt(pool.species().size()));
            if(data.start(species,biome,center,level.getGameTime(),pool.kind())){announce(level,"pokelab.swarm.started");return true;}
        }
        return false;
    }
    private static void announce(ServerLevel level,String key){
        for(ServerPlayer p:level.players())p.sendSystemMessage(Component.translatable(key));
    }
    private static boolean nearPlayer(ServerLevel level,BlockPos pos,int radius){
        for(ServerPlayer p:level.players())if(eligible(p)&&p.distanceToSqr(pos.getX()+0.5,pos.getY(),pos.getZ()+0.5)<=radius*radius)return true;
        return false;
    }
    private static BlockPos surface(ServerLevel level,BlockPos horizontal){
        if(!level.hasChunkAt(horizontal)||!level.getWorldBorder().isWithinBounds(horizontal))return null;
        int y=level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,horizontal.getX(),horizontal.getZ());
        if(y<=level.getMinBuildHeight()||y+1>=level.getMaxBuildHeight())return null;
        BlockPos p=new BlockPos(horizontal.getX(),y,horizontal.getZ());
        if(!level.getBlockState(p).isAir()||!level.getBlockState(p.above()).isAir()||!level.getFluidState(p).isEmpty())return null;
        var below=level.getBlockState(p.below());
        if(!below.isFaceSturdy(level,p.below(),Direction.UP)||!level.getFluidState(p.below()).isEmpty())return null;
        return p;
    }
    private static java.util.List<PokemonEntity> members(ServerLevel level,SwarmData.Active swarm){
        var center=swarm.center();
        int r=SwarmRules.OBSERVATION_RADIUS;
        var area=new AABB(center.getX()-r,center.getY()-64,center.getZ()-r,
            center.getX()+r+1,center.getY()+65,center.getZ()+r+1);
        String tag=SwarmRules.eventTag(swarm.id(),swarm.end());
        return level.getEntitiesOfClass(PokemonEntity.class,area,e->e.isAlive()&&e.getTags().contains(tag)
            &&e.getPokemon().getOwnerUUID()==null&&SwarmRules.within(e.getBlockX(),e.getBlockZ(),center.getX(),center.getZ(),r));
    }
    private static boolean spawn(ServerLevel level,SwarmData.Active swarm){
        for(int i=0;i<12;i++){
            int r=SwarmRules.RADIUS;
            int dx=level.random.nextInt(2*r+1)-r,dz=level.random.nextInt(2*r+1)-r;
            if(dx*dx+dz*dz>SwarmRules.RADIUS*SwarmRules.RADIUS)continue;
            BlockPos pos=surface(level,swarm.center().offset(dx,0,dz));
            if(pos==null||!swarm.biome().equals(biome(level,pos))||!nearPlayer(level,pos,96)||nearPlayer(level,pos,10))continue;
            try{
                // Native properties apply to the real Pokemon before it joins the world.
                // No bonus markers, no modifications to global spawn rates or Astral properties.
                var random=level.random;
                String bonus=SwarmRewards.properties(swarm.kind(),random.nextInt(100),random.nextInt(100),random.nextInt(100),random.nextBoolean());
                var entity=PokemonProperties.Companion.parse(swarm.species()+" level="+(5+random.nextInt(16))+bonus).createEntity(level);
                entity.moveTo(pos.getX()+0.5,pos.getY(),pos.getZ()+0.5,level.random.nextFloat()*360f,0f);
                if(!level.noCollision(entity))continue;
                var pokemon=entity.getPokemon();
                if(!pokemon.getShiny()&&random.nextDouble()<SwarmRewards.extraShinyChance(com.cobblemon.mod.common.Cobblemon.INSTANCE.getConfig().getShinyRate()))
                    pokemon.setShiny(true);
                entity.addTag("pokelab_swarm");
                entity.addTag(SwarmRules.eventTag(swarm.id(),swarm.end()));
                return level.addFreshEntity(entity);
            }catch(RuntimeException ex){LOG.warn("PokéLab outbreak spawn failed for {}",swarm.species(),ex);return false;}
        }
        return false;
    }
}
