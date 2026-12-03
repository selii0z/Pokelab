import io.github.selii0z.pokelab.ecology.RadarTier;
public class RadarTierTest {
 static int checks;
 static void check(boolean b){checks++;if(!b)throw new AssertionError("Check "+checks);}
 public static void main(String[] args){
  check(RadarTier.MK1.range==512&&RadarTier.MK2.range==2048&&RadarTier.MK3.range==8192);
  check(RadarTier.MK1.cost/20==5&&RadarTier.MK2.cost/20==15&&RadarTier.MK3.cost/20==40);
  for(var tier:RadarTier.values()){
   check(tier.within(tier.range,0));check(!tier.within(tier.range,1));
   check(!tier.within(Long.MIN_VALUE,0));check(tier.within(-tier.range/2,tier.range/2));
   check(tier.quantize(17)==32&&tier.quantize(-17)==-32);
   check(tier.quantize(Long.MAX_VALUE)==tier.range);check(tier.quantize(Long.MIN_VALUE)==-tier.range);
   check(tier.band(tier.range,0)==tier.range-tier.distanceBand);
   check(tier.bandEnd(tier.band(tier.range,0))==tier.range);
   check(RadarTier.joinWords((short)RadarTier.lowWord(tier.capacity),(short)RadarTier.highWord(tier.capacity))==tier.capacity);
  }
  System.out.println("PASS: "+checks+" checks (advanced radar tiers)");
 }
}
