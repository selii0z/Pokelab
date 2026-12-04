import io.github.selii0z.pokelab.research.*;
import java.util.*;
public class CraftingPlanTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(CraftingPlan.quantity(0)==1&&CraftingPlan.quantity(100)==64);
  check(CraftingPlan.adjust(1,-8)==1&&CraftingPlan.adjust(60,8)==64);
  check(CraftingPlan.adjust(64,Integer.MAX_VALUE)==64&&CraftingPlan.adjust(1,Integer.MIN_VALUE)==1);
  check(CraftingPlan.adjust(10,-1)==9&&CraftingPlan.adjust(10,8)==18);
  for(var entry:WikiEntry.values()){
   var rows=CraftingPlan.requirements(entry,64,id->0);
   check(rows.size()<=(entry==WikiEntry.EXCEPTIONAL_CHAMBER?6:5)&&rows.size()<=CraftingPlan.ROWS);
   check(rows.stream().mapToInt(CraftingPlan.Requirement::needed).sum()==576);
   check(!CraftingPlan.complete(rows)&&CraftingPlan.craftable(rows)==0);
   check(rows.equals(CraftingPlan.requirements(entry,64,id->-1)));
   var plenty=CraftingPlan.requirements(entry,64,id->Integer.MAX_VALUE);
   check(CraftingPlan.complete(plenty)&&CraftingPlan.craftable(plenty)>=64);
  }
  var chamber=CraftingPlan.requirements(WikiEntry.EXCEPTIONAL_CHAMBER,1,id->0);
  check(chamber.size()==6);
  check(chamber.stream().filter(row->row.item().equals("minecraft:netherite_block")).findFirst().orElseThrow().needed()==2);
  check(chamber.stream().filter(row->row.item().equals("pokelab:chromatic_crystallizer")).findFirst().orElseThrow().needed()==1);
  var stocks=Map.of("minecraft:iron_ingot",12,"pokelab:scientific_circuit",2,"minecraft:glass",4,"pokelab:biomaterial_purifier",1,"minecraft:amethyst_block",3);
  var rows=CraftingPlan.requirements(WikiEntry.EXTRACTOR,3,id->stocks.getOrDefault(id,0));
  check(rows.get(0).item().equals("minecraft:iron_ingot")&&rows.get(0).needed()==12&&rows.get(0).missing()==0);
  check(rows.stream().filter(r->r.item().equals("pokelab:biomaterial_purifier")).findFirst().orElseThrow().missing()==2);
  check(CraftingPlan.craftable(rows)==1&&!CraftingPlan.complete(rows));
  check(CraftingPlan.complete(CraftingPlan.requirements(WikiEntry.EXTRACTOR,1,id->stocks.getOrDefault(id,0))));
  check(!CraftingPlan.complete(List.of())&&CraftingPlan.craftable(List.of())==0);
  check(CraftingPlan.requirements(null,1,id->0).isEmpty());
  System.out.println("PASS: "+n+" checks (craft planning, quantities and inventory arithmetic)");
 }
}
