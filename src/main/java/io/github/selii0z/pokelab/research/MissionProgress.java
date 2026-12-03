package io.github.selii0z.pokelab.research;
import java.util.*;
/** Server calendar UTC. Monotonic periods avoid reopening claims when the clock goes backward. */
public final class MissionProgress {
    private long day=Long.MIN_VALUE,week=Long.MIN_VALUE;
    private final Set<String> daily=new HashSet<>(),weekly=new HashSet<>();
    private int claimed;
    public static long weekOf(long epochDay){return Math.floorDiv(epochDay+3,7);}
    public boolean advance(long today){
        boolean changed=false;long w=weekOf(today);
        if(today>day){day=today;daily.clear();claimed&=~1;changed=true;}
        if(w>week){week=w;weekly.clear();claimed&=~2;changed=true;}
        return changed;
    }
    public void observe(String species,long today){
        advance(today);
        if(species==null||species.isBlank())return;
        if(today==day&&daily.size()<Mission.DAILY.target)daily.add(species);
        if(weekOf(today)==week&&weekly.size()<Mission.WEEKLY.target)weekly.add(species);
    }
    public int progress(Mission m,int discoveries){return Math.min(m.target,m==Mission.DAILY?daily.size():m==Mission.WEEKLY?weekly.size():Math.max(0,discoveries));}
    public boolean claimed(Mission m){return (claimed&(1<<m.ordinal()))!=0;}
    public boolean claim(Mission m,int discoveries,long today,ResearchProfile p){
        advance(today);
        if((m==Mission.DAILY&&today!=day)||(m==Mission.WEEKLY&&weekOf(today)!=week))return false;
        if(claimed(m)||progress(m,discoveries)<m.target||p.xp()>=ResearchProfile.MAX)return false;
        p.award(m.reward);claimed|=1<<m.ordinal();return true;
    }
    public long day(){return day;}
    public long week(){return week;}
    public int flags(){return claimed;}
    public Set<String> daily(){return Set.copyOf(daily);}
    public Set<String> weekly(){return Set.copyOf(weekly);}
    public static MissionProgress restore(long day,long week,int flags,Collection<String> daily,Collection<String> weekly){
        MissionProgress p=new MissionProgress();p.day=day;p.week=week;p.claimed=flags&((1<<Mission.values().length)-1);
        daily.stream().filter(s->s!=null&&!s.isBlank()).limit(Mission.DAILY.target).forEach(p.daily::add);
        weekly.stream().filter(s->s!=null&&!s.isBlank()).limit(Mission.WEEKLY.target).forEach(p.weekly::add);
        return p;
    }
}
