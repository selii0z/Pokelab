package io.github.selii0z.pokelab.security;
/** Pure policy for physical laboratory menus. World access is checked separately. */
public final class SessionRules {
    private SessionRules(){}
    public static boolean actor(boolean sameViewer,boolean alive,boolean spectator){
        return sameViewer&&alive&&!spectator;
    }
    public static boolean location(boolean sameLevel,boolean loaded,double distanceSquared,boolean matchingBlock,boolean matchingEntity){
        return sameLevel&&loaded&&distanceSquared>=0&&distanceSquared<=64&&matchingBlock&&matchingEntity;
    }
}
