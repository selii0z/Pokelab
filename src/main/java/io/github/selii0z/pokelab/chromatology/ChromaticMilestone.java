package io.github.selii0z.pokelab.chromatology;
public enum ChromaticMilestone {
    BEGINNER(5,500), SPECIALIST(15,1500), EXPERT(30,3500), MASTER(60,8000);
    public final int target,reward;
    ChromaticMilestone(int target,int reward){this.target=target;this.reward=reward;}
    public int essence(){return target>=30?2:1;}
    public int bit(){return 1<<ordinal();}
    public static int safeFlags(int flags){return flags&((1<<values().length)-1);}
    public static ChromaticMilestone at(int n){return n>=0&&n<values().length?values()[n]:null;}
    public boolean eligible(int count,int flags){return count>=target&&(safeFlags(flags)&bit())==0;}
}
