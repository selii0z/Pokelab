package io.github.selii0z.pokelab.ecology;

/** Independent bonuses decided once, on creation of a new wild outbreak member. */
public final class SwarmRewards {
    private SwarmRewards(){}
    public static int ivChance(SwarmRules.Kind kind){
        return switch(kind){case COMMON->5;case EXCEPTIONAL->10;default->8;};
    }
    public static int perfectIvs(SwarmRules.Kind kind,int roll){
        return roll>=0&&roll<ivChance(kind)?kind==SwarmRules.Kind.EXCEPTIONAL?5:4:0;
    }
    public static boolean hiddenAbility(int roll){return roll>=0&&roll<5;}
    public static String sizeModifier(int roll,boolean large){
        return roll>=0&&roll<5?(large?"1.25":"0.80"):"";
    }
    /** Additional conditional chance for non-shiny members: native roll is never suppressed.
     * With unmodified native odds 1/r, the final chance is min(1,2/r).
     */
    public static double extraShinyChance(double rate){
        if(!Double.isFinite(rate)||rate<=1)return 0;
        return Math.min(1,1/(rate-1));
    }
    public static String properties(SwarmRules.Kind kind,int ivRoll,int abilityRoll,int sizeRoll,boolean large){
        var result=new StringBuilder();
        int n=perfectIvs(kind,ivRoll);
        if(n>0)result.append(" min_perfect_ivs=").append(n);
        if(hiddenAbility(abilityRoll))result.append(" hiddenability=true");
        String size=sizeModifier(sizeRoll,large);
        if(!size.isEmpty())result.append(" scale_modifier=").append(size);
        return result.toString();
    }
}
