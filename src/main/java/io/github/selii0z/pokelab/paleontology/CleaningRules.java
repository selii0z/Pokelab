package io.github.selii0z.pokelab.paleontology;
import java.util.List;
public final class CleaningRules {
    public static final int TICKS=160, COST=25, CAPACITY=20000;
    public static final List<String> FOSSILS=List.of("helix_fossil","dome_fossil","old_amber_fossil","root_fossil","claw_fossil","skull_fossil","armor_fossil","cover_fossil","plume_fossil","jaw_fossil","sail_fossil","fossilized_bird","fossilized_fish","fossilized_dino","fossilized_drake");
    public enum Result { FRAGMENT,FOSSIL,BIOMATERIAL }
    private CleaningRules(){}
    public static Result choose(boolean deep,int roll){
        if(roll<0||roll>=1000)throw new IllegalArgumentException("Expected 0..999");
        int rare=deep?20:5, fossil=deep?200:80;
        return roll<rare?Result.BIOMATERIAL:roll<rare+fossil?Result.FOSSIL:Result.FRAGMENT;
    }
    public static int advance(int progress,boolean paid){return Math.min(TICKS,Math.max(0,Math.min(TICKS,progress))+(paid?1:0));}
}
