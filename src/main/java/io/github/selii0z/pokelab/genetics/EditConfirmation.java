package io.github.selii0z.pokelab.genetics;
import java.util.UUID;
/** Session-local single-use button IDs; never recycle within a menu. */
public final class EditConfirmation {
    public static final int FIRST=32,LAST=127,TTL=200;
    public record Selection(UUID pokemon,int stat,int iv,int used){}
    private int next=FIRST,token;
    private long opened;
    private Selection selection;
    public int arm(Selection current,long now){
        if(now<0||token!=0||next>LAST||current==null||current.pokemon()==null||!OptimizationRules.canApply(current.stat(),current.iv(),current.used()))return 0;
        selection=current;opened=now;return token=next++;
    }
    public boolean valid(Selection current,long now){return token!=0&&now>=opened&&now-opened<TTL&&selection.equals(current);}
    public boolean consume(int id,Selection current,long now){
        if(id!=token||token==0)return false;
        boolean valid=valid(current,now);cancel();return valid;
    }
    public int token(){return token;}
    public boolean exhausted(){return next>LAST;}
    public void cancel(){token=0;selection=null;}
}
