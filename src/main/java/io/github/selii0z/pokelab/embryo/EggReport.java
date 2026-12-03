package io.github.selii0z.pokelab.embryo;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import io.github.selii0z.pokelab.incubation.EggTimer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import java.util.Arrays;

/** Read-only server bridge. No new Pokemon, no random rolls, no item mutation. */
public record EggReport(String[] text,int[] ivs,boolean available) {
    private static final Stats[] STATS={Stats.HP,Stats.ATTACK,Stats.DEFENCE,Stats.SPECIAL_ATTACK,Stats.SPECIAL_DEFENCE,Stats.SPEED};
    public static EggReport unavailable(){int[] iv=new int[6];Arrays.fill(iv,-1);return new EggReport(new String[AnalysisRules.FIELDS],iv,false);}
    public static EggReport read(ItemStack egg){
        if(!EggTimer.accepts(egg)||!ModList.get().isLoaded("cobbreeding"))return unavailable();
        try{
            PokemonProperties p=OptionalCobbreeding.read(egg.copy());
            if(p==null)return unavailable();
            int[] ivs=new int[6];Arrays.fill(ivs,-1);
            if(p.getIvs()!=null)for(int i=0;i<6;i++)ivs[i]=AnalysisRules.validIv(p.getIvs().get(STATS[i]));
            String[] text=new String[AnalysisRules.FIELDS];
            text[0]=AnalysisRules.text(p.getSpecies());text[1]=AnalysisRules.text(p.getForm());
            text[2]=AnalysisRules.text(p.getNature());text[3]=AnalysisRules.text(p.getAbility());
            text[4]=p.getGender()==null?"":AnalysisRules.text(p.getGender().name());
            text[5]=p.getShiny()==null?"":p.getShiny().toString();
            if(p.getMoves()!=null)for(int i=0;i<Math.min(4,p.getMoves().size());i++)text[6+i]=AnalysisRules.text(p.getMoves().get(i));
            // Preserve explicit appearance data only. Oversized aspect lists fail closed for preview.
            String aspects=p.getAspects()==null?"":String.join(",",new java.util.TreeSet<>(p.getAspects()));
            text[10]=aspects.length()<=AnalysisRules.TEXT_LENGTH?AnalysisRules.text(aspects):"!";
            text[11]=AbilityDiagnosis.classify(p);
            return new EggReport(text,ivs,true);
        }catch(RuntimeException|LinkageError ex){return unavailable();}
    }
    public int character(int field,int index){
        String s=text[field];return s!=null&&index<s.length()?s.charAt(index):0;
    }
}
