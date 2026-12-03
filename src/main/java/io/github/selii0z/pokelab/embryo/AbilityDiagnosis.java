package io.github.selii0z.pokelab.embryo;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.abilities.HiddenAbility;
import net.minecraft.resources.ResourceLocation;
import java.util.*;

/** Resolves only existing ability definitions; never rolls an ability or creates a Pokemon. */
final class AbilityDiagnosis {
    private AbilityDiagnosis(){}
    private static String normalize(String s){return s==null?"":s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]","");}
    static String classify(PokemonProperties p){
        try{
            String id=p.getSpecies(),ability=p.getAbility();
            if(id==null||id.isBlank()||ability==null||ability.isBlank())return "";
            var key=ResourceLocation.tryParse(id.contains(":")?id:"cobblemon:"+id);
            if(key==null)return "";
            var species=PokemonSpecies.getByIdentifier(key);
            if(species==null)return "";
            String formId=p.getForm();
            List<FormData> candidates=new ArrayList<>();
            if(formId!=null&&!formId.isBlank()){
                var form=species.getFormByName(formId);
                if(form==null)form=species.getFormByShowdownId(formId);
                if(form==null)return "";
                candidates.add(form);
            }else{
                candidates.add(species.getStandardForm());
                candidates.addAll(species.getForms());
            }
            boolean normal=false,hidden=false;
            String name=normalize(ability.contains(":")?ability.substring(ability.indexOf(':')+1):ability);
            if(name.isEmpty())return "";
            for(FormData form:candidates){
                if(form==null)return "";
                for(var entry:form.getAbilities()){
                    if(!normalize(entry.getTemplate().getName()).equals(name))continue;
                    if(entry instanceof HiddenAbility)hidden=true;else normal=true;
                }
            }
            return switch(AnalysisRules.abilityKind(normal,hidden)){case 1->"normal";case 2->"hidden";default->"";};
        }catch(RuntimeException|LinkageError ex){return "";}
    }
}
