package io.github.selii0z.pokelab.research;
import java.util.*;
import java.util.function.ToIntFunction;
/** Read-only direct-ingredient estimate for the bundled Wiki recipes. */
public final class CraftingPlan {
    public static final int TAB=14,OPEN=109,BACK=110,MINUS=111,PLUS=112,MINUS_EIGHT=113,PLUS_EIGHT=114,RESET=115;
    public static final int MAX_QUANTITY=64,ROWS=9;
    public record Requirement(String item,int perUnit,int needed,int owned){
        public int missing(){return Math.max(0,needed-owned);}
    }
    private CraftingPlan(){}
    public static int quantity(int value){return Math.max(1,Math.min(MAX_QUANTITY,value));}
    public static int adjust(int value,int delta){return (int)Math.max(1,Math.min(MAX_QUANTITY,(long)quantity(value)+delta));}
    public static List<Requirement> requirements(WikiEntry entry,int amount,ToIntFunction<String> inventory){
        if(entry==null)return List.of();
        var counts=new LinkedHashMap<String,Integer>();
        for(int i=0;i<9;i++){String item=entry.ingredient(i);if(!item.isEmpty())counts.merge(item,1,Integer::sum);}
        var rows=new ArrayList<Requirement>();
        counts.forEach((item,perUnit)->rows.add(new Requirement(item,perUnit,perUnit*quantity(amount),Math.max(0,inventory.applyAsInt(item)))));
        return List.copyOf(rows);
    }
    public static boolean complete(List<Requirement> rows){return !rows.isEmpty()&&rows.stream().allMatch(r->r.missing()==0);}
    public static int craftable(List<Requirement> rows){return rows.isEmpty()?0:rows.stream().mapToInt(r->r.owned()/r.perUnit()).min().orElse(0);}
}
