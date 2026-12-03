import io.github.selii0z.pokelab.paleontology.FossilMilestone;
public class FossilMilestoneTest{
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Check "+n);}
 public static void main(String[] args){
  int flags=0,total=0;
  for(var goal:FossilMilestone.values()){
   check(!goal.eligible(goal.target-1,flags));
   check(goal.eligible(goal.target,flags));flags|=goal.bit();total+=goal.reward;
   check(!goal.eligible(4096,flags));
  }
  check(total==1550);check(FossilMilestone.safeFlags(-1)==7);
  check(FossilMilestone.at(-1)==null&&FossilMilestone.at(3)==null);
  System.out.println("PASS: "+n+" checks (fossil lifetime milestones)");
 }
}
