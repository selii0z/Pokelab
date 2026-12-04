import io.github.selii0z.pokelab.ecology.*;
import static io.github.selii0z.pokelab.ecology.SwarmRules.Kind.*;
public class WeatherSwarmTest {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  String p="minecraft:plains",s="minecraft:snowy_plains";
  check(SwarmRules.choose(p,false,false,false,false,4).kind()==EXCEPTIONAL);
  check(SwarmRules.choose(p,true,true,false,false,5).kind()==STORM);
  check(SwarmRules.choose(p,true,true,false,false,204).kind()==STORM);
  check(SwarmRules.choose(p,true,true,false,false,205).kind()==COMMON);
  check(SwarmRules.choose(p,false,false,true,true,154).kind()==LUNAR);
  check(SwarmRules.choose(p,false,false,true,false,154).kind()==COMMON);
  check(SwarmRules.choose(s,true,false,false,false,304).kind()==POLAR);
  check(SwarmRules.choose(s,false,false,false,false,304).kind()==COMMON);
  check(SwarmRules.fullMoon(0)&&SwarmRules.fullMoon(192000)&&!SwarmRules.fullMoon(24000));
  check(SwarmRules.Kind.fromCode(99)==COMMON);
  check(SwarmRules.waveLimit(EXCEPTIONAL,7)==1&&SwarmRules.waveLimit(EXCEPTIONAL,8)==0);
  check(SwarmRules.waveLimit(STORM,18)==0);
  check(SwarmRules.waveLimit(STORM,0,0)==8);
  check(SwarmRules.waveLimit(EXCEPTIONAL,0,0)==4);
  check(SwarmRules.waveLimit(EXCEPTIONAL,4,4)==0);
  for(String biome:new String[]{p,s,"minecraft:forest","minecraft:taiga","minecraft:desert"}){
   for(int roll:new int[]{0,5,154,204,304,999}){
    var pool=SwarmRules.choose(biome,true,true,true,true,roll);
    for(String id:pool.species()){
     check(SwarmRules.validSpecies(id));
     check(RadarMath.species(RadarMath.speciesCode(id)).equals(id));
    }
   }
  }
  System.out.println("PASS: "+n+" checks (weather outbreaks)");
 }
}
