package io.github.selii0z.pokelab.research;
import java.util.*;
import java.util.function.ToIntFunction;
/** Fixed acyclic reference recipes, all output one item. Stock is allocated once per item. */
public final class CraftingTree {
    public static final int TAB=17,OPEN=127,BACK=19,VIEW=18,PREV=0,NEXT=1;
    public static final int STOCK_LIMIT=32,ROWS=6;
    public record Row(String item,int needed,int used,int toMake,boolean component){
        public int missing(){return component?0:toMake;}
    }
    public record Plan(List<Row> components,List<Row> materials){
        public boolean ready(){return materials.stream().noneMatch(r->r.missing()>0);}
        public int missing(){return materials.stream().mapToInt(Row::missing).sum();}
        public List<Row> rows(boolean showComponents){return showComponents?components:materials;}
    }
    private static final Map<String,Map<String,Integer>> RECIPES=recipes();
    private CraftingTree(){}
    private static Map<String,Map<String,Integer>> recipes(){
        var result=new LinkedHashMap<String,Map<String,Integer>>();
        for(var e:WikiEntry.values()){
            var ingredients=new LinkedHashMap<String,Integer>();
            for(int i=0;i<9;i++){String id=e.ingredient(i);if(!id.isEmpty())ingredients.merge(id,1,Integer::sum);}
            result.put("pokelab:"+e.id,Collections.unmodifiableMap(ingredients));
        }
        // Verified bundled crafting JSONs, not arbitrary modpack recipes.
        result.put("pokelab:scientific_circuit",ordered("minecraft:iron_ingot",2,"minecraft:redstone",2,"minecraft:copper_ingot",1));
        result.put("pokelab:research_terminal",ordered("minecraft:iron_ingot",5,"minecraft:glass",1,"pokelab:scientific_circuit",2,"minecraft:redstone",1));
        return Collections.unmodifiableMap(result);
    }
    private static Map<String,Integer> ordered(Object... args){
        var m=new LinkedHashMap<String,Integer>();
        for(int i=0;i<args.length;i+=2)m.put((String)args[i],(Integer)args[i+1]);
        return Collections.unmodifiableMap(m);
    }
    private static void visit(String id,Set<String> active,Set<String> done,List<String> order){
        if(done.contains(id))return;
        if(!active.add(id))throw new IllegalStateException("Cyclic reference recipe: "+id);
        for(String child:RECIPES.getOrDefault(id,Map.of()).keySet())visit(child,active,done,order);
        active.remove(id);done.add(id);order.add(id);
    }
    public static List<String> stockItems(WikiEntry entry){
        if(entry==null)return List.of();
        String root="pokelab:"+entry.id;
        var order=new ArrayList<String>();visit(root,new HashSet<>(),new HashSet<>(),order);
        order.remove(root);Collections.reverse(order);
        if(order.size()>STOCK_LIMIT)throw new IllegalStateException("Reference tree exceeds stock budget");
        return List.copyOf(order);
    }
    public static Plan plan(WikiEntry entry,int amount,ToIntFunction<String> stock){
        if(entry==null)return new Plan(List.of(),List.of());
        var demand=new HashMap<String,Integer>();
        for(var part:RECIPES.get("pokelab:"+entry.id).entrySet())demand.put(part.getKey(),part.getValue()*CraftingPlan.quantity(amount));
        var components=new ArrayList<Row>();var materials=new ArrayList<Row>();
        for(String id:stockItems(entry)){
            int needed=demand.getOrDefault(id,0);if(needed<=0)continue;
            int used=Math.min(needed,Math.max(0,stock.applyAsInt(id))),remaining=needed-used;
            var recipe=RECIPES.get(id);boolean component=recipe!=null;
            var row=new Row(id,needed,used,remaining,component);
            if(component){
                components.add(row);
                for(var part:recipe.entrySet())if(remaining>0)demand.merge(part.getKey(),remaining*part.getValue(),Integer::sum);
            }else materials.add(row);
        }
        // Show dependency components in fabrication order (children before parents).
        Collections.reverse(components);
        return new Plan(List.copyOf(components),List.copyOf(materials));
    }
    public static int pages(int n){return Math.max(1,(n+ROWS-1)/ROWS);}
    public static int page(int requested,int n){return Math.max(0,Math.min(pages(n)-1,requested));}
}
