package io.github.selii0z.pokelab.paleontology;
public enum FossilMilestone {
    FIRST_COLLECTION(3,150), RESEARCHER(8,400), EXPERT(15,1000);
    public final int target,reward;
    FossilMilestone(int target,int reward){this.target=target;this.reward=reward;}
    public int bit(){return 1<<ordinal();}
    public static int safeFlags(int flags){return flags&((1<<values().length)-1);}
    public static FossilMilestone at(int n){return n>=0&&n<values().length?values()[n]:null;}
    public boolean eligible(int count,int flags){return count>=target&&(safeFlags(flags)&bit())==0;}
}
