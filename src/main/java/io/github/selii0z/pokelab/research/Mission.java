package io.github.selii0z.pokelab.research;
public enum Mission {
    DAILY(5,100), WEEKLY(25,600), DISCOVER_10(10,250), DISCOVER_50(50,1000), DISCOVER_100(100,2500), DISCOVER_250(250,6000);
    public final int target,reward;
    Mission(int target,int reward){this.target=target;this.reward=reward;}
    public boolean permanent(){return this!=DAILY&&this!=WEEKLY;}
    public static Mission at(int i){return i>=0&&i<values().length?values()[i]:null;}
}
