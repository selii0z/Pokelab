import io.github.selii0z.pokelab.chromatology.ExceptionalRecipeGuide;
import io.github.selii0z.pokelab.chromatology.ExceptionalCrystallizationRules;
import java.util.HashMap;
public final class ExceptionalRecipeGuideTest{
    static void check(boolean b,String label){if(!b)throw new AssertionError(label);}
    public static void main(String[] args){
        for(var recipe:ExceptionalRecipeGuide.PREVIEW){
            var counts=new HashMap<String,Integer>();
            var empty=ExceptionalRecipeGuide.describe(recipe,counts,id->true);
            check(empty.missingKinds()==recipe.ingredients().size(),"empty");
            check(empty.minutes()==120&&empty.energyPerTick()==60&&empty.energy()==8640000,"estimate");
            check(empty.energyBeyondReserve(5000000)==3640000,"deficit");
            for(var i:recipe.ingredients())counts.put(i.item(),i.count()+1);
            var full=ExceptionalRecipeGuide.describe(recipe,counts,id->true);
            check(full.allCountsPresent()&&full.registryComplete(),"counts only");
            var missing=ExceptionalRecipeGuide.describe(recipe,counts,id->!id.equals(ExceptionalCrystallizationRules.SHARD));
            check(!missing.allCountsPresent()&&!missing.registryComplete(),"missing registry");
            var output=ExceptionalRecipeGuide.describe(recipe,counts,id->!id.equals(recipe.output()));
            check(output.allCountsPresent()&&!output.registryComplete(),"output unresolved independently");
            counts.put(recipe.ingredients().getFirst().item(),-10);
            check(ExceptionalRecipeGuide.describe(recipe,counts,id->true).lines().getFirst().present()==0,"negative clamp");
        }
        System.out.println("PASS: provisional catalogue counts, missing IDs and energy estimates");
    }
}
