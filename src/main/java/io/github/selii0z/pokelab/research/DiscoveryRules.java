package io.github.selii0z.pokelab.research;
/** Server-side species discovery, independent of form or individual Pokemon. */
public final class DiscoveryRules {
    public static final int REWARD=25;
    private DiscoveryRules(){}
    public static boolean valid(String species){
        return species!=null&&species.length()<=256&&species.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");
    }
    public static boolean record(java.util.Set<String> known,String species){
        return valid(species)&&known.add(species);
    }
}
