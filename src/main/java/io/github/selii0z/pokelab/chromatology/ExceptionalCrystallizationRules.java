package io.github.selii0z.pokelab.chromatology;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/**
 * Experimental, registry-independent recipe catalogue for cross-mod production.
 * Not connected to the existing crystallizer until its inventory, saved cycle,
 * progress synchronization and optional dependencies have been adapted.
 */
public final class ExceptionalCrystallizationRules {
    public static final String CRYSTAL = "pokecontracts:cristal_chromatique";
    public static final String CORE = "pokecontracts:noyau_perfection";
    public static final String RAID = "cobblemonraiddens:raid_crystal_block";
    public static final String SHARD = "cobblemonraiddens:raid_shard";

    public record Ingredient(String item, int count) {
        public Ingredient {
            Objects.requireNonNull(item);
            if (item.isBlank() || count <= 0) throw new IllegalArgumentException("Invalid ingredient");
        }
    }

    public record Recipe(String id, String output, List<Ingredient> ingredients,
                         int durationTicks, int energyPerTick, boolean requiresRaidPlacement) {
        public Recipe {
            Objects.requireNonNull(id);
            Objects.requireNonNull(output);
            ingredients = List.copyOf(ingredients);
            if (ingredients.isEmpty() || durationTicks <= 0 || energyPerTick <= 0)
                throw new IllegalArgumentException("Invalid production parameters");
            if (ingredients.stream().map(Ingredient::item).distinct().count() != ingredients.size()
                || ingredients.stream().anyMatch(i -> i.item().equals(output)))
                throw new IllegalArgumentException("Duplicate or self-referential ingredient");
        }
        public long totalEnergy() { return (long) durationTicks * energyPerTick; }
        public boolean available(Predicate<String> registered, boolean raidPlacementVerified) {
            return (!requiresRaidPlacement || raidPlacementVerified) && registered.test(output)
                && ingredients.stream().allMatch(i -> registered.test(i.item()));
        }
        /**
         * Minimum input slots for this recipe with empty dedicated slots and native
         * stack limits. Component differences may require extra slots; never merge
         * stacks by ID alone. Zero/missing stack limit is a hard compatibility failure.
         */
        public int minimumInputSlots(ToIntFunction<String> stackLimit) {
            Objects.requireNonNull(stackLimit);
            int slots = 0;
            for (Ingredient ingredient : ingredients) {
                int limit = stackLimit.applyAsInt(ingredient.item());
                if (limit <= 0) throw new IllegalArgumentException("Unresolved stack limit: " + ingredient.item());
                slots = Math.addExact(slots, (int) (((long) ingredient.count() + limit - 1) / limit));
            }
            return slots;
        }
        /**
         * Experimental catalogue must not become craftable just because IDs exist.
         * These gates must be satisfied by a version-qualified integration and
         * an approved recipe definition before a future machine starts a cycle.
         */
        public boolean productionAvailable(Predicate<String> registered,
                                           boolean balanceApproved,
                                           boolean dependenciesVerified,
                                           boolean raidPlacementVerified) {
            return balanceApproved && dependenciesVerified && available(registered, raidPlacementVerified);
        }
        // Inventory counts must be aggregated across slots by the server.
        public boolean ready(Map<String, Integer> inventory, Predicate<String> registered,
                             boolean unlocked, boolean outputEmpty, boolean raidPlacementVerified) {
            return unlocked && outputEmpty && available(registered, raidPlacementVerified)
                && ingredients.stream().allMatch(i -> inventory.getOrDefault(i.item(), 0) >= i.count());
        }
        public int advance(int progress, boolean paid) {
            int bounded = Math.clamp(progress, 0, durationTicks);
            return paid && bounded < durationTicks ? bounded + 1 : bounded;
        }
    }

    private static Ingredient item(String id, int count) { return new Ingredient(id, count); }

    /**
     * Provisional balance. Durations are explicit inputs to avoid locking a
     * twelve-hour cycle into the eventual machine. At 20 TPS, one minute = 1200 ticks.
     * Pokelab-native reagents are provisional substitutes for unverified Z crystals/caps.
     */
    public static List<Recipe> recipes(int crystalMinutes, int coreMinutes, int raidMinutes) {
        return List.of(
            new Recipe("exceptional_crystal", CRYSTAL, List.of(
                item("cobblemon:master_ball", 2), item("minecraft:netherite_block", 4),
                item("minecraft:nether_star", 4), item("minecraft:emerald_block", 16),
                item(SHARD, 64), item("pokelab:chromatic_reagent", 6)),
                ticks(crystalMinutes), 60, false),
            new Recipe("exceptional_core", CORE, List.of(
                item("cobblemon:master_ball", 2), item("minecraft:netherite_block", 4),
                item("minecraft:nether_star", 4), item("minecraft:emerald_block", 16),
                item(SHARD, 64), item("pokelab:genetic_reagent", 4)),
                ticks(coreMinutes), 60, false),
            new Recipe("raid_stone", RAID, List.of(
                item(CRYSTAL, 1), item(CORE, 1), item(SHARD, 8),
                item("minecraft:amethyst_block", 4), item("minecraft:diamond_block", 2)),
                ticks(raidMinutes), 60, true)
        );
    }

    private static int ticks(int minutes) {
        if (minutes < 1 || minutes > 1440) throw new IllegalArgumentException("Duration out of range");
        return Math.multiplyExact(minutes, 1200);
    }

    private ExceptionalCrystallizationRules() {}
}
