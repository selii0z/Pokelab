import io.github.selii0z.pokelab.research.*;
import java.util.*;
public class WikiEntryTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(WikiEntry.values().length==9);Set<String> ids=new HashSet<>();
  for(var e:WikiEntry.values()){check(ids.add(e.id));check(e.available(-1));for(int i=0;i<9;i++)check(e.ingredient(i).matches("(minecraft|pokelab):[a-z0-9_]+"));check(WikiEntry.at(e.ordinal())==e);check(e.ingredient(-1).isEmpty());}
  check(WikiEntry.EXTRACTOR.ingredient(4).equals("pokelab:biomaterial_purifier"));
  check(WikiEntry.CRYSTALLIZER.ingredient(4).equals("pokelab:dna_extractor"));
  check(WikiEntry.CRYSTALLIZER.linked()==WikiEntry.EXTRACTOR&&WikiEntry.EXTRACTOR.linked()==WikiEntry.PURIFIER);
  check(!WikiEntry.EXTRACTOR.available(1<<Technology.GENETICS.ordinal()));
  check(WikiEntry.EXTRACTOR.available((1<<Technology.GENETICS.ordinal())|(1<<Technology.BIOCHEMISTRY.ordinal())));
  check(WikiEntry.SYNTHESIZER.available(0)&&WikiEntry.GENERATOR.available(0));check(WikiEntry.at(9)==null);
  check(WikiEntry.EXCEPTIONAL_CHAMBER.linked()==WikiEntry.CRYSTALLIZER);
  check(WikiEntry.EXCEPTIONAL_CHAMBER.ingredient(4).equals("pokelab:chromatic_crystallizer"));
  check(!WikiEntry.EXCEPTIONAL_CHAMBER.available(1<<Technology.CHROMATOLOGY.ordinal()));
  for(var entry:WikiEntry.values())check(WikiEntry.fromButton(entry.button())==entry&&entry.button()!=WikiEntry.LINK);
  System.out.println("PASS: "+n+" checks (wiki crafting layouts and research gates)");
 }
}
