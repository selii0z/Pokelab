package io.github.selii0z.pokelab.genetics;
/** In-game resource recipes only; no Pokemon or egg mutations. */
public final class ExtractionRules {
    public static final int CAPACITY=20000;
    public enum Recipe {
        EXTRACT(2,600,30), STABILIZE(1,400,40);
        public final int amount,ticks,cost;
        Recipe(int amount,int ticks,int cost){this.amount=amount;this.ticks=ticks;this.cost=cost;}
        public int required(int slot){return switch(slot){case 0->amount;case 1,2->1;default->0;};}
        public boolean ready(int primary,int vial,int reagent,boolean matchingReagent,boolean emptyOutput){
            return primary>=amount&&vial>=1&&reagent>=1&&matchingReagent&&emptyOutput;
        }
        public int advance(int progress,boolean paid){return Math.min(ticks,Math.max(0,Math.min(ticks,progress))+(paid?1:0));}
    }
    private ExtractionRules(){}
}
