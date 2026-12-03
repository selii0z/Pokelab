package io.github.selii0z.pokelab.chromatology;
/** Fictional in-game resources. Each recipe preserves or reduces the number of chromatic units. */
public final class CrystallizationRules {
    public static final int CAPACITY=30000;
    public enum Recipe {
        PURIFY(1,400,40), CRYSTALLIZE(2,600,50), STABILIZE(1,800,60);
        public final int amount,ticks,cost;
        Recipe(int amount,int ticks,int cost){this.amount=amount;this.ticks=ticks;this.cost=cost;}
        public int required(int slot){return switch(slot){case 0->amount;case 1,2->1;default->0;};}
        public boolean ready(int primary,int vial,int reagent,boolean matchingReagent,boolean emptyOutput){
            return primary>=amount&&vial>=1&&reagent>=1&&matchingReagent&&emptyOutput;
        }
        public int advance(int progress,boolean paid){return Math.min(ticks,Math.max(0,Math.min(ticks,progress))+(paid?1:0));}
    }
    private CrystallizationRules(){}
}
