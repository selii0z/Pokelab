package io.github.selii0z.pokelab.chromatology;

/** Conservative provisional component policy. Never consumes an altered or charged ingredient. */
public final class ExceptionalIngredientPolicy {
    private ExceptionalIngredientPolicy(){}
    public enum Result { ELIGIBLE, WRONG_ITEM, UNRESOLVED, ALTERED, CHARGED, INVALID_CHARGE }
    public static Result check(String expected,String actual,boolean registered,boolean matchesDefault,Integer raidEnergy){
        if(!registered)return Result.UNRESOLVED;
        if(!expected.equals(actual))return Result.WRONG_ITEM;
        if(ExceptionalCrystallizationRules.SHARD.equals(expected)){
            if(raidEnergy==null||raidEnergy<0)return Result.INVALID_CHARGE;
            if(raidEnergy>0)return Result.CHARGED;
        }
        return matchesDefault?Result.ELIGIBLE:Result.ALTERED;
    }
}
