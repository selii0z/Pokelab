import io.github.selii0z.pokelab.incubation.IncubatorTier;
import java.util.*;
public class IncubatorTierTest {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("Check "+checks);}
    public static void main(String[] args){
        check(IncubatorTier.MK1.eggs==1&&IncubatorTier.MK1.eggSlot(0)==0);
        check(IncubatorTier.MK2.eggs==3&&IncubatorTier.MK3.eggs==6);
        for(var tier:IncubatorTier.values()){
            Set<Integer> slots=new HashSet<>();for(int i=0;i<tier.eggs;i++)slots.add(tier.eggSlot(i));
            check(slots.size()==tier.eggs&&!slots.contains(1));check(tier.capacity>tier.cost());
            check(tier.step(true)>tier.step(false));check(tier.nextIndex(tier.eggs-1,1)==0);
            check(tier.nextIndex(-1,0)==tier.eggs-1);
        }
        check(IncubatorTier.MK2.totalCostPerTick()==90);check(IncubatorTier.MK3.totalCostPerTick()==240);
        check(IncubatorTier.MK3.step(false)==80&&IncubatorTier.MK3.step(true)==120);
        for(int energy:new int[]{-1,0,20000,32768,60000,65535,65536,120000,1000000,Integer.MAX_VALUE}){
            int low=(short)IncubatorTier.lowWord(energy),high=(short)IncubatorTier.highWord(energy);
            check(IncubatorTier.joinWords(low,high)==energy);
        }
        int cursor=0;Set<Integer> processed=new HashSet<>();
        for(int i=0;i<6;i++){processed.add(cursor);cursor=IncubatorTier.MK3.nextIndex(cursor,1);}
        check(processed.size()==6);
        System.out.println("PASS: "+checks+" checks (incubator tiers)");
    }
}
