package io.github.selii0z.pokelab.chromatology;

/** Per-menu, short-lived, single-use confirmation. No recycled IDs within a session. */
public final class ExceptionalConfirmation {
    public static final int FIRST=100,LAST=30000,TTL=200;
    public enum Action { START, CANCEL }
    public record Selection(Action action,int recipe,long revision){}
    private int next=FIRST,token;
    private long armedAt;
    private Selection selection;
    public int arm(Selection current,long now){
        if(current==null||current.action()==null||current.recipe()<0||current.recipe()>2||current.revision()<0
                ||now<0||token!=0||next>LAST)return 0;
        selection=current;armedAt=now;return token=next++;
    }
    public boolean valid(Selection current,long now){
        return token!=0&&now>=armedAt&&now-armedAt<TTL&&selection.equals(current);
    }
    public boolean consume(int id,Selection current,long now){
        if(token==0||id!=token)return false;
        boolean accepted=valid(current,now);clear();return accepted;
    }
    public int token(){return token;}
    public int remaining(long now){return token==0||now<armedAt||now-armedAt>=TTL?0:(int)(TTL-(now-armedAt));}
    public void clear(){token=0;selection=null;}
}
