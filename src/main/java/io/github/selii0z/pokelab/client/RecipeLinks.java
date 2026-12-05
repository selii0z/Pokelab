package io.github.selii0z.pokelab.client;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
/** Optional bridge. This class has no JEI dependencies and is safe without JEI. */
final class RecipeLinks {
    private static Predicate<ItemStack> opener=stack->false;
    private RecipeLinks(){}
    static void install(Predicate<ItemStack> callback){opener=callback;}
    static void reset(){opener=stack->false;}
    static boolean open(ItemStack stack){return !stack.isEmpty()&&opener.test(stack.copy());}
}
