package io.github.selii0z.pokelab.client;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.pokemon.abilities.HiddenAbility;
import net.minecraft.resources.ResourceLocation;
import java.util.*;

/** Public species definitions, not an individual Pokemon's stats or a prediction of egg genetics. */
record SpeciesDossier(String primary,String secondary,float heightDm,float weightHg,int[] stats,List<Ability> abilities,List<EvolutionTarget> evolutions) {
    record Ability(String id,boolean hidden){}
    record EvolutionTarget(String species,String form){}
    static SpeciesDossier read(String id,String formId){
        try{
            var key=ResourceLocation.tryParse(id);if(key==null)return null;
            var species=PokemonSpecies.getByIdentifier(key);if(species==null)return null;
            var form=species.getStandardForm();
            if(!io.github.selii0z.pokelab.research.VariantLog.STANDARD.equals(formId)){form=species.getFormByName(formId);if(form==null)form=species.getFormByShowdownId(formId);}
            if(form==null)return null;
            Stats[] order={Stats.HP,Stats.ATTACK,Stats.DEFENCE,Stats.SPECIAL_ATTACK,Stats.SPECIAL_DEFENCE,Stats.SPEED};
            int[] stats=new int[6];
            for(int i=0;i<6;i++)stats[i]=form.getBaseStats().getOrDefault(order[i],-1);
            List<Ability> abilities=new ArrayList<>();
            for(var ability:form.getAbilities()){
                var entry=new Ability(ability.getTemplate().getName(),ability instanceof HiddenAbility);
                if(!abilities.contains(entry))abilities.add(entry);
            }
            Set<EvolutionTarget> evolutions=new LinkedHashSet<>();
            for(var evolution:form.getEvolutions()){
                var result=evolution.getResult();
                if(result!=null&&result.getSpecies()!=null&&!result.getSpecies().isBlank())evolutions.add(new EvolutionTarget(result.getSpecies(),result.getForm()==null?"":result.getForm()));
            }
            return new SpeciesDossier(form.getPrimaryType().getName(),form.getSecondaryType()==null?"":form.getSecondaryType().getName(),form.getHeight(),form.getWeight(),stats,List.copyOf(abilities),List.copyOf(evolutions));
        }catch(RuntimeException|LinkageError ex){return null;}
    }
    int total(){int sum=0;for(int n:stats){if(n<0)return -1;sum+=n;}return sum;}
}
