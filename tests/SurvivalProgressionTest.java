import io.github.selii0z.pokelab.research.*;
import java.util.*;
import static io.github.selii0z.pokelab.research.ResearchProfile.Result.*;
public final class SurvivalProgressionTest {
    private static int checks;
    private static void check(boolean b){if(!b)throw new AssertionError("Check "+(checks+1));checks++;}
    public static void main(String[] args){
        var profile=new ResearchProfile();var discoveries=new HashSet<String>();var missions=new MissionProgress();
        check(profile.xp()==0&&profile.points()==0);
        check(profile.unlock(Technology.FIELD_SCANNER)==INSUFFICIENT_XP);
        check(!DiscoveryRules.record(discoveries,""));check(!DiscoveryRules.record(discoveries,null));
        check(!DiscoveryRules.record(discoveries,"BAD id"));check(!DiscoveryRules.record(discoveries,"cobblemon:"));
        check(!DiscoveryRules.record(discoveries,"a:"+"b".repeat(256)));
        long spent=0;
        for(int i=1;i<=250;i++){
            String species="cobblemon:species_"+i;
            check(DiscoveryRules.record(discoveries,species));
            profile.award(DiscoveryRules.REWARD);
            for(int repeat=0;repeat<3;repeat++)check(!DiscoveryRules.record(discoveries,species));
            missions.observe(species,100);
            for(var mission:Mission.values())if(mission.permanent()&&missions.claim(mission,discoveries.size(),100,profile))
                check(!missions.claim(mission,discoveries.size(),100,profile));
            for(var t:Technology.values()){
                var result=JournalRules.eligibility(JournalRules.technologyMask(profile),profile.xp(),profile.points(),t);
                check(profile.unlock(t)==result);
                if(result==UNLOCKED)spent+=t.cost;
            }
            check(profile.points()==profile.xp()-spent);
            if(i==1)check(profile.unlocked().contains(Technology.FIELD_SCANNER)&&profile.points()==0);
            if(i==50)check(profile.unlocked().contains(Technology.BIOLOGY)&&profile.unlocked().contains(Technology.ENGINEERING));
            if(i%25==0){
                var known=profile.unlocked();profile=ResearchProfile.restore(profile.xp(),profile.points(),known);
                check(profile.unlocked().equals(known));
                missions=MissionProgress.restore(missions.day(),missions.week(),missions.flags(),missions.daily(),missions.weekly());
            }
        }
        check(profile.unlocked().size()==Technology.values().length);
        check(profile.xp()==16000);
        long total=Arrays.stream(Technology.values()).mapToLong(t->t.cost).sum();
        check(spent==total&&profile.points()==16000-total);
        check(ResearchProfile.restore(-1,500,List.of()).xp()==0);
        check(ResearchProfile.restore(10,500,List.of()).points()==10);
        check(ResearchProfile.restore(10,-1,List.of()).points()==0);
        check(ResearchProfile.restore(Long.MAX_VALUE,Long.MAX_VALUE,List.of()).xp()==ResearchProfile.MAX);
        check(ResearchProfile.restore(200,100,List.of(Technology.RADAR_III)).unlocked().equals(Set.of(Technology.FOUNDATIONS)));
        var clock=new MissionProgress();var p=new ResearchProfile();
        for(int i=0;i<5;i++)clock.observe("cobblemon:test_"+i,11);
        check(!clock.claim(Mission.DAILY,0,10,p));
        for(int i=5;i<40;i++)clock.observe("cobblemon:test_"+i,10);
        check(clock.weekly().size()==5);
        check(!clock.claim(Mission.WEEKLY,0,10,p));
        check(clock.claim(Mission.DAILY,0,11,p));
        check(!clock.claim(Mission.DAILY,0,11,p));
        clock.advance(12);check(clock.daily().isEmpty());
        System.out.println("PASS: "+checks+" checks (survival progression); "+profile.unlocked().size()+" technologies, "+total+" PR spent, "+profile.points()+" PR remaining");
    }
}
