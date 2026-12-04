package io.github.selii0z.pokelab.chromatology;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
/** Informational catalogue: counts by item ID do not certify component eligibility. */
public final class ExceptionalRecipeGuide {
    private ExceptionalRecipeGuide(){}
    public static final List<ExceptionalCrystallizationRules.Recipe> PREVIEW=ExceptionalCrystallizationRules.recipes(120,120,120);
    public record Line(String item,int required,int present,boolean registered){
        public int missing(){return Math.max(0,required-present);}
        public boolean sufficient(){return registered&&missing()==0;}
    }
    public record Summary(List<Line> lines,boolean outputRegistered,long energy,int minutes,int energyPerTick){
        public Summary{lines=List.copyOf(lines);}
        public boolean allCountsPresent(){return lines.stream().allMatch(Line::sufficient);}
        public int missingKinds(){return (int)lines.stream().filter(l->!l.sufficient()).count();}
        public boolean registryComplete(){return outputRegistered&&lines.stream().allMatch(Line::registered);}
        public long energyBeyondReserve(int stored){return Math.max(0L,energy-Math.max(0,stored));}
    }
    public static Summary describe(ExceptionalCrystallizationRules.Recipe recipe,Map<String,Integer> counts,Predicate<String> registered){
        var lines=new ArrayList<Line>();
        for(var i:recipe.ingredients()){
            boolean known=registered.test(i.item());
            lines.add(new Line(i.item(),i.count(),known?Math.max(0,counts.getOrDefault(i.item(),0)):0,known));
        }
        return new Summary(lines,registered.test(recipe.output()),recipe.totalEnergy(),recipe.durationTicks()/1200,recipe.energyPerTick());
    }
}
