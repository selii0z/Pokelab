import io.github.selii0z.pokelab.chromatology.ExceptionalCrystallizationRules;
import java.util.HashMap;

public final class ExceptionalCrystallizationTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        var recipes = ExceptionalCrystallizationRules.recipes(120, 120, 30);
        check(recipes.size() == 3, "three recipes");
        for (var recipe : recipes) {
            var inventory = new HashMap<String,Integer>();
            for (var i : recipe.ingredients()) inventory.put(i.item(), i.count());
            check(recipe.ready(inventory, id -> true, true, true, true), "exact ingredients");
            check(!recipe.ready(inventory, id -> !id.equals(recipe.output()), true, true, true), "missing output mod");
            check(!recipe.ready(inventory, id -> true, false, true, true), "research gate");
            check(!recipe.ready(inventory, id -> true, true, false, true), "output occupied");
            var first = recipe.ingredients().getFirst();
            inventory.put(first.item(), first.count()-1);
            check(!recipe.ready(inventory, id -> true, true, true, true), "insufficient material");
            check(recipe.advance(100, false) == 100, "no power");
            check(recipe.advance(recipe.durationTicks()-1, true) == recipe.durationTicks(), "completion");
            check(recipe.advance(recipe.durationTicks(), true) == recipe.durationTicks(), "no overflow");
            check(recipe.totalEnergy() > 0, "positive cost");
        }
        check(!recipes.get(2).available(id -> true, false), "unverified raid placement");
        check(recipes.get(2).available(id -> true, true), "verified raid placement");
        check(recipes.get(0).durationTicks() == 144000, "two hours at 20 TPS");
        check(recipes.get(2).durationTicks() == 36000, "thirty minutes at 20 TPS");
        try {
            ExceptionalCrystallizationRules.recipes(0, 120, 30);
            throw new AssertionError("zero duration accepted");
        } catch (IllegalArgumentException expected) {}
        System.out.println("PASS: exceptional crystallization rules");
    }
}
