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
  var generator=new TransferBudget(80);
  generator.spend(100,50);check(generator.remaining(100)==30);
  // A direct spend on the next tick must not retain the previous tick's consumption.
  generator.spend(101,20);check(generator.remaining(101)==60);
  generator.spend(102,0);check(generator.remaining(102)==80);
  generator.spend(103,60);generator.spend(103,100);check(generator.remaining(103)==0);
  generator.spend(104,1);check(generator.remaining(104)==79);
  // Two chamber faces share one 1000 FE/t allowance; simulations do not spend it.
  var chamber=new TransferBudget(1000);
  check(chamber.offer(30,1280)==1000);check(chamber.offer(30,1280)==1000);
  chamber.spend(30,640);check(chamber.offer(30,1000)==360);
  chamber.spend(30,360);check(chamber.offer(30,1)==0);
  check(chamber.offer(31,1280)==1000);
  var rng=new java.util.Random(61);var shared=new TransferBudget(80);
  for(long tick=0;tick<200;tick++){
   int remaining=80;
   for(int call=0;call<12;call++){
    int request=rng.nextInt(140)-10;
    if(rng.nextBoolean()){
     check(shared.offer(tick,request)==Math.min(Math.max(0,request),remaining));
    }else{
     shared.spend(tick,request);remaining-=Math.min(Math.max(0,request),remaining);
    }
    check(shared.remaining(tick)==remaining);
   }
  }
  System.out.println("PASS: "+n+" checks (battery tiers and shared transfer allowance)");
 }
}
