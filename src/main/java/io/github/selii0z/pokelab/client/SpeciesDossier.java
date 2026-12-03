package io.github.selii0z.pokelab.client;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.pokemon.abilities.HiddenAbility;
import net.minecraft.resources.ResourceLocation;
import java.util.*;

/** Public species definitions, not an individual Pokemon's stats or a prediction of egg genetics. */
record SpeciesDossier(String primary,String secondary,float heightDm,float weightHg,int[] stats,List<Ability> abilities) {
    record Ability(String id,boolean hidden){}
    static SpeciesDossier read(String id){
        try{
            var key=ResourceLocation.tryParse(id);if(key==null)return null;
            var species=PokemonSpecies.getByIdentifier(key);if(species==null)return null;
            var form=species.getStandardForm();if(form==null)return null;
            Stats[] order={Stats.HP,Stats.ATTACK,Stats.DEFENCE,Stats.SPECIAL_ATTACK,Stats.SPECIAL_DEFENCE,Stats.SPEED};
            int[] stats=new int[6];
            for(int i=0;i<6;i++)stats[i]=form.getBaseStats().getOrDefault(order[i],-1);
            List<Ability> abilities=new ArrayList<>();
            for(var ability:form.getAbilities()){
                var entry=new Ability(ability.getTemplate().getName(),ability instanceof HiddenAbility);
                if(!abilities.contains(entry))abilities.add(entry);
            }
            return new SpeciesDossier(form.getPrimaryType().getName(),form.getSecondaryType()==null?"":form.getSecondaryType().getName(),form.getHeight(),form.getWeight(),stats,List.copyOf(abilities));
        }catch(RuntimeException|LinkageError ex){return null;}
    }
    int total(){int sum=0;for(int n:stats){if(n<0)return -1;sum+=n;}return sum;}
}
