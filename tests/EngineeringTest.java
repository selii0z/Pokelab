import io.github.selii0z.pokelab.energy.*;
public class EngineeringTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  check(BatteryTier.BASIC.capacity==100000&&BatteryTier.BASIC.transfer==160);
  check(BatteryTier.ADVANCED.capacity==1000000&&BatteryTier.ADVANCED.transfer==640);
  check(BatteryTier.INDUSTRIAL.capacity==5000000&&BatteryTier.INDUSTRIAL.transfer==1280);
  var b=new TransferBudget(640);
  check(b.offer(10,1000)==640);check(b.offer(10,1000)==640);
  b.spend(10,200);check(b.remaining(10)==440);b.spend(10,800);check(b.remaining(10)==0);
  check(b.offer(11,800)==640);b.spend(11,-1);check(b.remaining(11)==640);
  var low=new TransferBudget(160);low.spend(5,100);check(low.offer(5,100)==60);low.spend(5,60);check(low.remaining(5)==0);
  System.out.println("PASS: "+n+" checks (battery tiers and shared transfer allowance)");
 }
}
