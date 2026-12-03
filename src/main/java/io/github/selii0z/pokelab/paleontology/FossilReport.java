package io.github.selii0z.pokelab.paleontology;
import com.cobblemon.mod.common.api.fossil.Fossils;
import net.minecraft.world.item.ItemStack;
import java.util.*;
/** Read-only bridge to the native fossil registry. Never creates Pokemon or consumes samples. */
public record FossilReport(int status,String id,String species,String form){
    public static final int EMPTY=0,COMPLETE=1,PARTIAL=2,INVALID=3,UNAVAILABLE=4;
    public static boolean accepts(ItemStack stack){
        try{return !stack.isEmpty()&&Fossils.isFossilIngredient(stack);}catch(RuntimeException|LinkageError ex){return false;}
    }
    public static FossilReport read(List<ItemStack> samples){
        if(samples.isEmpty())return new FossilReport(EMPTY,"","","");
        try{
            if(samples.stream().anyMatch(s->!accepts(s)))return new FossilReport(INVALID,"","","");
            var fossil=Fossils.getFossilByItemStacks(samples);
            if(fossil==null)return new FossilReport(Fossils.getSubFossilByItemStacks(samples)!=null?PARTIAL:INVALID,"","","");
            var result=fossil.getResult();
            String id=fossil.getIdentifier().toString();
            if(result==null||!FossilRules.validId(id)||result.getSpecies()==null)return new FossilReport(UNAVAILABLE,"","","");
            return new FossilReport(COMPLETE,id,result.getSpecies(),result.getForm()==null?"":result.getForm());
        }catch(RuntimeException|LinkageError ex){return new FossilReport(UNAVAILABLE,"","","");}
    }
}
