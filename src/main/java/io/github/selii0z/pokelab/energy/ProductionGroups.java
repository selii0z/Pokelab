package io.github.selii0z.pokelab.energy;
public final class ProductionGroups {
    public static final int GROUPS=4;
    private ProductionGroups(){}
    public static int restore(int value){return value>=0&&value<=GROUPS?value:0;}
    public static int next(int value){return (restore(value)+1)%(GROUPS+1);}
    public static boolean matches(int scope,int group){return scope>=0&&scope<=GROUPS&&(scope==0||scope==group);}
    public static boolean held(boolean individual,boolean collective){return individual||collective;}
}
