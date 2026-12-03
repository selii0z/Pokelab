package io.github.selii0z.pokelab.genetics;
import java.util.UUID;
/** One reserved lifetime operation. Unknown legacy operations are not fabricated. */
public record EditRecord(int index,int stat,int before,UUID player,long tick,int status) {
    public static final int RESERVED=1,APPLIED=2,UNCERTAIN=3;
    public EditRecord {
        if(index<1||index>OptimizationRules.LIMIT||!OptimizationRules.canApply(stat,before,index-1)||player==null||tick<0||status<RESERVED||status>UNCERTAIN)throw new IllegalArgumentException("Invalid edit record");
    }
    public EditRecord finish(boolean success){return new EditRecord(index,stat,before,player,tick,success?APPLIED:UNCERTAIN);}
}
