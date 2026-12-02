import io.github.selii0z.pokelab.research.*;
public class ResearchTest {
    static int checks;
    static void check(boolean b){checks++;if(!b)throw new AssertionError("Check "+checks);}
    public static void main(String[] args){
        var p=new ResearchProfile();check(p.level()==1);check(p.unlocked().contains(Technology.FOUNDATIONS));
        check(p.unlock(Technology.RADAR_I)==ResearchProfile.Result.MISSING_PREREQUISITES);
        check(p.unlock(Technology.FIELD_SCANNER)==ResearchProfile.Result.INSUFFICIENT_XP);
        p.award(400);check(p.xp()==400 && p.points()==400);
        check(p.unlock(Technology.FIELD_SCANNER)==ResearchProfile.Result.UNLOCKED);
        check(p.unlock(Technology.FIELD_SCANNER)==ResearchProfile.Result.ALREADY_UNLOCKED);check(p.points()==375);
        check(p.unlock(Technology.ECOLOGY)==ResearchProfile.Result.UNLOCKED);
        check(p.unlock(Technology.RADAR_I)==ResearchProfile.Result.UNLOCKED);check(p.points()==75 && p.xp()==400);
        check(p.unlock(Technology.INCUBATION)==ResearchProfile.Result.INSUFFICIENT_POINTS);
        var restored=new ResearchProfile(p.xp(),p.points(),p.unlocked());check(restored.unlocked().equals(p.unlocked()));check(restored.points()==75);
        var q=new ResearchProfile();check(q.points()==0 && !q.unlocked().contains(Technology.RADAR_I));
        try{p.award(-1);throw new AssertionError();}catch(IllegalArgumentException expected){checks++;}
        p.award(ResearchProfile.MAX);p.award(1);check(p.xp()==ResearchProfile.MAX && p.points()<=p.xp());check(p.level()==100);
        check(new ResearchProfile(100,100,java.util.List.of(Technology.RADAR_III)).unlocked().size()==1);
        System.out.println("PASS: "+checks+" checks (pure Java research core)");
    }
}
