package io.github.selii0z.pokelab.research;
public enum StudyGoal {
    SPECIMENS(3,50,true), HABITATS(2,50,true), OWNED(1,75,true),
    ALTERNATE(1,100,false), SHINY(1,250,false);
    public final int target,reward;
    public final boolean core;
    StudyGoal(int target,int reward,boolean core){this.target=target;this.reward=reward;this.core=core;}
    public static StudyGoal at(int i){return i>=0&&i<values().length?values()[i]:null;}
}
