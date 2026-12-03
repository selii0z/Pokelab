import io.github.selii0z.pokelab.research.*;
import java.util.*;
public class CraftingTreeTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 static CraftingTree.Row find(List<CraftingTree.Row> rows,String id){return rows.stream().filter(r->r.item().equals(id)).findFirst().orElseThrow();}
 public static void main(String[] args){
  var zero=CraftingTree.plan(WikiEntry.CRYSTALLIZER,1,id->0);
  check(find(zero.components(),"pokelab:dna_extractor").toMake()==1);
  check(find(zero.components(),"pokelab:biomaterial_purifier").toMake()==1);
  check(find(zero.components(),"pokelab:scientific_circuit").needed()==3);
  check(find(zero.materials(),"minecraft:iron_ingot").needed()==18);
  check(find(zero.materials(),"minecraft:redstone").needed()==6);
  check(find(zero.materials(),"minecraft:glass").needed()==4);
  check(find(zero.materials(),"minecraft:amethyst_block").needed()==3);
  check(zero.components().get(0).item().equals("pokelab:scientific_circuit"));
  var half=CraftingTree.plan(WikiEntry.CRYSTALLIZER,2,id->switch(id){case "pokelab:dna_extractor","pokelab:scientific_circuit"->1;case "minecraft:iron_ingot"->6;default->0;});
  check(find(half.components(),"pokelab:dna_extractor").used()==1);
  check(find(half.components(),"pokelab:scientific_circuit").needed()==4);
  check(find(half.components(),"pokelab:scientific_circuit").toMake()==3);
  check(find(half.materials(),"minecraft:iron_ingot").needed()==22);
  check(find(half.materials(),"minecraft:iron_ingot").missing()==16);
  var ctrl=CraftingTree.plan(WikiEntry.CONTROLLER,1,id->0);
  check(find(ctrl.components(),"pokelab:scientific_circuit").toMake()==3);
  check(find(ctrl.materials(),"minecraft:iron_ingot").needed()==15);
  check(find(ctrl.materials(),"minecraft:redstone").needed()==7);
  var stocked=CraftingTree.plan(WikiEntry.CRYSTALLIZER,2,id->999);
  check(stocked.ready()&&stocked.missing()==0&&stocked.components().size()==2);
  check(stocked.components().stream().allMatch(r->r.toMake()==0));
  for(var entry:WikiEntry.values()){
    var ids=CraftingTree.stockItems(entry);check(ids.size()<=CraftingTree.STOCK_LIMIT&&new HashSet<>(ids).size()==ids.size());
    var plan=CraftingTree.plan(entry,64,id->0);check(!plan.ready()&&plan.missing()>0);
    check(plan.materials().stream().noneMatch(r->r.item().startsWith("pokelab:")));
    check(CraftingTree.plan(entry,64,id->Integer.MAX_VALUE).ready());
  }
  check(CraftingTree.page(99,13)==2&&CraftingTree.page(-1,13)==0&&CraftingTree.pages(0)==1);
  System.out.println("PASS: "+n+" checks (shared stock, recursive crafting and bounds)");
 }
}
