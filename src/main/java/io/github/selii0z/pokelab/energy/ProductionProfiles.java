package io.github.selii0z.pokelab.energy;
public final class ProductionProfiles {
    public static final int COUNT=5,ALL=31,CUSTOM_FIRST=3;
    private ProductionProfiles(){}
    public static int safe(int mask){return mask&ALL;}
    public static boolean custom(int profile){return profile>=CUSTOM_FIRST&&profile<COUNT;}
    public static int mask(int profile,int custom){
        return switch(profile){case 0->0;case 1->24;case 2->ALL;case 3,4->safe(custom);default->ALL;};
    }
    public static boolean held(int mask,int group){return group>=0&&group<=ProductionGroups.GROUPS&&(safe(mask)&(1<<group))!=0;}
    public static int toggle(int mask,int group){return group>=0&&group<=ProductionGroups.GROUPS?safe(mask)^(1<<group):safe(mask);}
}
