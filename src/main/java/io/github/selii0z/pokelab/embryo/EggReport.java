package io.github.selii0z.pokelab.embryo;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import io.github.selii0z.pokelab.incubation.EggTimer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import java.lang.reflect.Method;
import java.util.Arrays;

/** Read-only bridge to Cobbreeding's own extraction routine, invoked only on the server.
 * Never calls create(), roll(), hatch(), or writes components. Missing API fails closed.
 */
public record EggReport(String[] text,int[] ivs,boolean available) {
    private static final Stats[] STATS={Stats.HP,Stats.ATTACK,Stats.DEFENCE,Stats.SPECIAL_ATTACK,Stats.SPECIAL_DEFENCE,Stats.SPEED};
    public static EggReport unavailable(){int[] iv=new int[6];Arrays.fill(iv,-1);return new EggReport(new String[6],iv,false);}
    public static EggReport read(ItemStack egg){
        if(!EggTimer.accepts(egg)||!ModList.get().isLoaded("cobbreeding"))return unavailable();
        try{
            Class<?> type=Class.forName("ludichat.cobbreeding.EggUtilities");
            Method extract=type.getMethod("extractProperties",ItemStack.class);
            Object result=extract.invoke(null,egg.copy());
            if(!(result instanceof PokemonProperties p))return unavailable();
            int[] ivs=new int[6];Arrays.fill(ivs,-1);
            if(p.getIvs()!=null)for(int i=0;i<6;i++)ivs[i]=AnalysisRules.validIv(p.getIvs().get(STATS[i]));
            String[] text={
                AnalysisRules.text(p.getSpecies()),AnalysisRules.text(p.getForm()),AnalysisRules.text(p.getNature()),
                AnalysisRules.text(p.getAbility()),p.getGender()==null?"":AnalysisRules.text(p.getGender().name()),
                p.getShiny()==null?"":p.getShiny().toString()
            };
            return new EggReport(text,ivs,true);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ex){return unavailable();}
    }
    public int character(int field,int index){
        String s=text[field];return s!=null&&index<s.length()?s.charAt(index):0;
    }
}
