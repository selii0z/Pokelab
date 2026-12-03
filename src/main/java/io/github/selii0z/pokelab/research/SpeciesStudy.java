package io.github.selii0z.pokelab.research;
import java.util.*;
/** Bounded lifetime goals per species and player. UUIDs are Cobblemon Pokemon IDs, not entity IDs. */
public final class SpeciesStudy {
    private final Set<UUID> specimens=new HashSet<>();
    private boolean owned;
    private int claimed;
    public boolean observe(UUID pokemon,boolean owner){
        boolean changed=pokemon!=null&&specimens.size()<StudyGoal.SPECIMENS.target&&specimens.add(pokemon);
        if(owner&&!owned){owned=true;changed=true;}
        return changed;
    }
    public Set<UUID> specimens(){return Set.copyOf(specimens);}
    public boolean owned(){return owned;}
    public int flags(){return claimed;}
    public boolean claimed(StudyGoal goal){return (claimed&(1<<goal.ordinal()))!=0;}
    public int progress(StudyGoal goal,int habitats,VariantLog variants){
        int value=switch(goal){
            case SPECIMENS->specimens.size();
            case HABITATS->Math.max(0,habitats);
            case OWNED->owned?1:0;
            case ALTERNATE->variants.entries().keySet().stream().anyMatch(f->!VariantLog.STANDARD.equals(f))?1:0;
            case SHINY->variants.entries().values().stream().anyMatch(v->(v&VariantLog.SHINY)!=0)?1:0;
        };
        return Math.min(goal.target,value);
    }
    /** Equivalent to 100% of core objectives; optional shiny/form goals do not count. */
    public boolean coreComplete(int habitats){
        return specimens.size()>=StudyGoal.SPECIMENS.target&&habitats>=StudyGoal.HABITATS.target&&owned;
    }
    public int percent(int habitats,VariantLog variants){
        int complete=0,total=0;
        for(var goal:StudyGoal.values())if(goal.core){total++;if(progress(goal,habitats,variants)>=goal.target)complete++;}
        return complete*100/total;
    }
    public boolean claim(StudyGoal goal,int habitats,VariantLog variants,ResearchProfile profile){
        if(!profile.unlocked().contains(Technology.BIOLOGY)||claimed(goal)||progress(goal,habitats,variants)<goal.target||profile.xp()>=ResearchProfile.MAX)return false;
        profile.award(goal.reward);claimed|=1<<goal.ordinal();return true;
    }
    public static SpeciesStudy restore(Collection<UUID> ids,boolean owned,int flags){
        SpeciesStudy result=new SpeciesStudy();
        for(UUID id:ids)if(id!=null&&result.specimens.size()<StudyGoal.SPECIMENS.target)result.specimens.add(id);
        result.owned=owned;result.claimed=flags&((1<<StudyGoal.values().length)-1);return result;
    }
}
