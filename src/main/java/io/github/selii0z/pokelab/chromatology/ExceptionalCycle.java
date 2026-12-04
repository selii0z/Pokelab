package io.github.selii0z.pokelab.chromatology;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import io.github.selii0z.pokelab.chromatology.ExceptionalCrystallizationRules.Recipe;

/**
 * Pure planning engine. No Minecraft inventory is mutated here.
 * The future server adapter must supply exact component fingerprints,
 * enforce permissions and commit input, output, FE and cycle changes together
 * on the server thread. A Snapshot is a fingerprint, never a second inventory.
 */
public final class ExceptionalCycle {
    private ExceptionalCycle() {}
    public static final int SCHEMA=1;

    public record Stack(String item, String components, int count) {
        public static final Stack EMPTY=new Stack("", "", 0);
        public Stack {
            Objects.requireNonNull(item);
            Objects.requireNonNull(components);
            if(count<0 || (count==0 && (!item.isEmpty()||!components.isEmpty()))
                    || (count>0 && item.isBlank())) throw new IllegalArgumentException("Invalid stack");
        }
        Stack subtract(int amount) {
            if(amount<0||amount>count)throw new IllegalArgumentException("Invalid debit");
            return amount==count?EMPTY:new Stack(item,components,count-amount);
        }
    }
    public record Debit(int slot,int amount) {
        public Debit {
            if(slot<0||amount<=0)throw new IllegalArgumentException("Invalid debit");
        }
    }
    public record Gate(boolean unlocked,boolean balanceApproved,boolean dependenciesVerified,
                       boolean raidPlacementVerified,boolean outputEmpty) {
        boolean allows(Recipe recipe,Predicate<String> registered) {
            return unlocked&&outputEmpty&&recipe.productionAvailable(registered,balanceApproved,
                dependenciesVerified,raidPlacementVerified);
        }
    }
    public record Snapshot(int schema, Recipe recipe, List<Stack> inputs,
                           List<Debit> debits, int progress) {
        public Snapshot {
            Objects.requireNonNull(recipe);
            inputs=List.copyOf(inputs);debits=List.copyOf(debits);
        }
    }
    public enum Status { BLOCKED, NO_POWER, ADVANCED, READY }
    public record Step(Status status,Snapshot snapshot,int energyCost) {}
    public record Completion(List<Stack> remaining,String output,int count) {
        public Completion { remaining=List.copyOf(remaining); }
    }

    /** Deterministic lowest-slot-first allocation; eligibility can reject charged or special stacks. */
    private static Optional<List<Debit>> allocate(Recipe recipe,List<Stack> inventory,Predicate<Stack> eligible) {
        var result=new ArrayList<Debit>();
        for(var ingredient:recipe.ingredients()){
            int missing=ingredient.count();
            for(int i=0;i<inventory.size()&&missing>0;i++){
                Stack s=inventory.get(i);
                if(s.count()==0||!s.item().equals(ingredient.item())||!eligible.test(s))continue;
                int take=Math.min(missing,s.count());
                result.add(new Debit(i,take));missing-=take;
            }
            if(missing!=0)return Optional.empty();
        }
        return Optional.of(List.copyOf(result));
    }

    public static Optional<Snapshot> start(Recipe recipe,List<Stack> inventory,Gate gate,
                                         Predicate<String> registered,Predicate<Stack> eligible) {
        if(!gate.allows(recipe,registered))return Optional.empty();
        var copy=List.copyOf(inventory);
        return allocate(recipe,copy,eligible).map(d->new Snapshot(SCHEMA,recipe,copy,d,0));
    }

    /** Reject changed approved recipe, corrupt data, changed stacks/components, or unavailable inputs. */
    public static Optional<Snapshot> restore(Snapshot saved,Recipe approved,List<Stack> live,Gate gate,
                                           Predicate<String> registered,Predicate<Stack> eligible) {
        if(saved==null||approved==null||saved.schema()!=SCHEMA||!saved.recipe().equals(approved)
                ||saved.progress()<0||saved.progress()>approved.durationTicks()
                ||!saved.inputs().equals(live)||!gate.allows(approved,registered))return Optional.empty();
        return allocate(approved,live,eligible).filter(saved.debits()::equals).map(d->saved);
    }

    /** Cost is a proposal, not a debit. The adapter must apply the returned state and cost atomically. */
    public static Step step(Snapshot saved,Recipe approved,List<Stack> live,Gate gate,
                            Predicate<String> registered,Predicate<Stack> eligible,int availableEnergy) {
        if(restore(saved,approved,live,gate,registered,eligible).isEmpty())return new Step(Status.BLOCKED,saved,0);
        if(saved.progress()==approved.durationTicks())return new Step(Status.READY,saved,0);
        if(availableEnergy<approved.energyPerTick())return new Step(Status.NO_POWER,saved,0);
        int next=saved.progress()+1;
        var snapshot=new Snapshot(SCHEMA,approved,saved.inputs(),saved.debits(),next);
        return new Step(next==approved.durationTicks()?Status.READY:Status.ADVANCED,snapshot,approved.energyPerTick());
    }

    /**
     * Preview one complete inventory replacement. No partial debit or duplicated output.
     * Adapter must revalidate and install this once, clearing the live cycle in the same mutation.
     * Calling this pure method twice is NOT a durable transaction receipt.
     */
    public static Optional<Completion> completion(Snapshot saved,Recipe approved,List<Stack> live,Gate gate,
                                                  Predicate<String> registered,Predicate<Stack> eligible) {
        if(restore(saved,approved,live,gate,registered,eligible).isEmpty()
                ||saved.progress()!=approved.durationTicks())return Optional.empty();
        var remaining=new ArrayList<>(live);
        for(Debit d:saved.debits())remaining.set(d.slot(),remaining.get(d.slot()).subtract(d.amount()));
        return Optional.of(new Completion(remaining,approved.output(),1));
    }

    /** ContainerData transports short values; two unsigned words preserve a nonnegative int. */
    public static int lowWord(int value){if(value<0)throw new IllegalArgumentException();return value&65535;}
    public static int highWord(int value){if(value<0)throw new IllegalArgumentException();return value>>>16;}
    public static int fromWords(int low,int high){
        int value=((high&65535)<<16)|(low&65535);
        if(value<0)throw new IllegalArgumentException("Negative progress");
        return value;
    }
}
