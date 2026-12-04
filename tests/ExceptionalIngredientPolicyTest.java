import io.github.selii0z.pokelab.chromatology.ExceptionalIngredientPolicy;
import io.github.selii0z.pokelab.chromatology.ExceptionalCrystallizationRules;
import static io.github.selii0z.pokelab.chromatology.ExceptionalIngredientPolicy.Result.*;
public final class ExceptionalIngredientPolicyTest{
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        String shard=ExceptionalCrystallizationRules.SHARD,crystal=ExceptionalCrystallizationRules.CRYSTAL;
        check(ExceptionalIngredientPolicy.check(shard,shard,true,true,0)==ELIGIBLE);
        check(ExceptionalIngredientPolicy.check(shard,shard,true,false,1)==CHARGED);
        check(ExceptionalIngredientPolicy.check(shard,shard,true,false,100)==CHARGED);
        check(ExceptionalIngredientPolicy.check(shard,shard,true,true,null)==INVALID_CHARGE);
        check(ExceptionalIngredientPolicy.check(shard,shard,true,true,-1)==INVALID_CHARGE);
        check(ExceptionalIngredientPolicy.check(shard,shard,true,false,0)==ALTERED);
        check(ExceptionalIngredientPolicy.check(shard,crystal,true,true,0)==WRONG_ITEM);
        check(ExceptionalIngredientPolicy.check(crystal,crystal,false,true,null)==UNRESOLVED);
        check(ExceptionalIngredientPolicy.check(crystal,crystal,true,true,null)==ELIGIBLE);
        check(ExceptionalIngredientPolicy.check(crystal,crystal,true,false,null)==ALTERED);
        System.out.println("PASS: native ingredient component policy");
    }
}
