package io.github.selii0z.pokelab.security;
import java.util.*;
/** Bounded chronological audit of successful player-initiated configuration actions. */
public final class MachineAudit {
    public static final int LIMIT=64;
    public enum Kind {
        ASSIGN(1), GRANT(1), REVOKE(1), ACCESS(1), PIPES(1), NAME(1),
        HOLD(2), COLLECTIVE(2), PROFILE(2), GROUP(2),
        AUTO(3), FACE(3), REDSTONE(3), RECIPE(3);
        public final int category;
        Kind(int category){this.category=category;}
        public static Kind byId(int id){return id>=0&&id<values().length?values()[id]:null;}
    }
    public record Entry(long tick,UUID actor,String name,Kind kind,String detail){}
    private final ArrayDeque<Entry> entries=new ArrayDeque<>();
    private static String clean(String s,int max){
        if(s==null)return "";
        StringBuilder out=new StringBuilder();s.codePoints().filter(c->!Character.isISOControl(c)&&Character.getType(c)!=Character.FORMAT&&Character.getType(c)!=Character.SURROGATE&&Character.getType(c)!=Character.LINE_SEPARATOR&&Character.getType(c)!=Character.PARAGRAPH_SEPARATOR&&c!=0xa7).forEach(c->{if(out.length()+Character.charCount(c)<=max)out.appendCodePoint(c);});return out.toString();
    }
    public void add(long tick,UUID actor,String name,Kind kind,String detail){
        if(tick<0||actor==null||kind==null)return;
        if(entries.size()==LIMIT)entries.removeFirst();
        entries.addLast(new Entry(tick,actor,clean(name,40),kind,clean(detail,40)));
    }
    public List<Entry> oldest(){return List.copyOf(entries);}
    public List<Entry> newest(int filter){var result=new ArrayList<Entry>();var it=entries.descendingIterator();while(it.hasNext()){var e=it.next();if(filter==0||e.kind().category==filter)result.add(e);}return List.copyOf(result);}
    public void clear(){entries.clear();}
}
