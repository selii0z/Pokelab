package io.github.selii0z.pokelab.research;
import io.github.selii0z.pokelab.chromatology.ChromaticMilestone;
import io.github.selii0z.pokelab.paleontology.FossilMilestone;
public final class NotificationSummary {
    public static final int TAB=11,OPEN=14,FIRST=52,LAST=56;
    public enum Category { RESEARCH, MISSIONS, FOSSILS, SHINY, ESSENCE }
    private final int[] counts=new int[Category.values().length];
    private Technology first;
    public static NotificationSummary read(ResearchProfile p,MissionProgress missions,int observed,int fossils,int fossilFlags,int shiny,int shinyFlags,int essenceFlags){
        var s=new NotificationSummary();
        int mask=JournalRules.technologyMask(p);
        for(var t:Technology.values())if(JournalRules.eligibility(mask,p.xp(),p.points(),t)==ResearchProfile.Result.UNLOCKED&&branch(t)!=null){
            s.counts[0]++;if(s.first==null)s.first=t;
        }
        if(p.xp()<ResearchProfile.MAX){
            for(var m:Mission.values())if(!missions.claimed(m)&&missions.progress(m,observed)>=m.target)s.counts[1]++;
            if(JournalRules.known(mask,Technology.PALEONTOLOGY))for(var m:FossilMilestone.values())if(m.eligible(fossils,fossilFlags))s.counts[2]++;
            if(JournalRules.known(mask,Technology.CHROMATOLOGY))for(var m:ChromaticMilestone.values())if(m.eligible(shiny,shinyFlags))s.counts[3]++;
        }
        if(JournalRules.known(mask,Technology.CHROMATOLOGY))for(var m:ChromaticMilestone.values())if(m.eligible(shiny,essenceFlags))s.counts[4]++;
        return s;
    }
    public static ResearchBranch branch(Technology t){for(var b:ResearchBranch.values())if(b.contains(t))return b;return null;}
    public int count(Category c){return counts[c.ordinal()];}
    public int total(){int sum=0;for(int n:counts)sum+=n;return sum;}
    public Technology first(){return first;}
    public static Category category(int id){return id>=FIRST&&id<=LAST?Category.values()[id-FIRST]:null;}
}
