import io.github.selii0z.pokelab.paleontology.CleaningRules;
import static io.github.selii0z.pokelab.paleontology.CleaningRules.Result.*;
public class CleaningTest {
 public static void main(String[] args){
  int checks=0;
  for(boolean deep:new boolean[]{false,true}){
   int[] counts=new int[3];
   for(int roll=0;roll<1000;roll++)counts[CleaningRules.choose(deep,roll).ordinal()]++;
   if(counts[BIOMATERIAL.ordinal()]!=(deep?20:5)||counts[FOSSIL.ordinal()]!=(deep?200:80)||counts[FRAGMENT.ordinal()]!=(deep?780:915))throw new AssertionError("weights");checks++;
  }
  if(CleaningRules.advance(159,true)!=160||CleaningRules.advance(159,false)!=159||CleaningRules.advance(160,true)!=160)throw new AssertionError("clock");checks++;
  if(CleaningRules.TICKS*CleaningRules.COST!=4000||CleaningRules.FOSSILS.size()!=15||new java.util.HashSet<>(CleaningRules.FOSSILS).size()!=15)throw new AssertionError("resources");checks++;
  try{CleaningRules.choose(false,1000);throw new AssertionError("invalid roll");}catch(IllegalArgumentException expected){checks++;}
  System.out.println("PASS: "+checks+" checks (1000 outcomes per sediment tier and cleaning clock)");
 }
}
