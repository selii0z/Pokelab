package io.github.selii0z.pokelab.chromatology;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import io.github.selii0z.pokelab.chromatology.ExceptionalCycle.*;
import io.github.selii0z.pokelab.chromatology.ExceptionalCrystallizationRules.Recipe;

/**
 * Compact checkpoint for the server-owned cycle. Contains no withdrawable items.
 * The future machine saves this alongside its real inventory and FE in one
 * block-entity tag. Component strings must be canonical, lossless fingerprints
 * supplied by the adapter. Digest detects inconsistent data, not malicious edits.
 */
public final class ExceptionalCheckpoint {
    private ExceptionalCheckpoint() {}
    public static final int SCHEMA = 1;
    public record Saved(int schema, String recipeId, int progress, String digest) {}

    public static Saved capture(Snapshot snapshot) {
        if (snapshot.schema()!=ExceptionalCycle.SCHEMA || snapshot.progress()<0
                || snapshot.progress()>snapshot.recipe().durationTicks())
            throw new IllegalArgumentException("Invalid checkpoint");
        return new Saved(SCHEMA,snapshot.recipe().id(),snapshot.progress(),digest(snapshot));
    }

    /** Rebuild allocation from live inventory; never trust persisted item quantities. */
    public static Optional<Snapshot> resume(Saved saved, Recipe approved, List<Stack> live,
            Gate gate, Predicate<String> registered, Predicate<Stack> eligible) {
        if (saved==null || approved==null || saved.schema()!=SCHEMA
                || !approved.id().equals(saved.recipeId()) || saved.progress()<0
                || saved.progress()>approved.durationTicks() || saved.digest()==null
                || !saved.digest().matches("[0-9a-f]{64}")) return Optional.empty();
        return ExceptionalCycle.start(approved,live,gate,registered,eligible)
            .map(start->new Snapshot(start.schema(),approved,start.inputs(),start.debits(),saved.progress()))
            .filter(snapshot->digest(snapshot).equals(saved.digest()));
    }

    private static String digest(Snapshot s) {
        try {
            MessageDigest d=MessageDigest.getInstance("SHA-256");
            number(d,SCHEMA); number(d,s.schema()); number(d,s.progress());
            Recipe r=s.recipe();
            string(d,r.id()); string(d,r.output());
            number(d,r.durationTicks()); number(d,r.energyPerTick());
            number(d,r.requiresRaidPlacement()?1:0);
            number(d,r.ingredients().size());
            for(var i:r.ingredients()){string(d,i.item());number(d,i.count());}
            number(d,s.inputs().size());
            for(var stack:s.inputs()){
                string(d,stack.item());string(d,stack.components());number(d,stack.count());
            }
            number(d,s.debits().size());
            for(var debit:s.debits()){number(d,debit.slot());number(d,debit.amount());}
            return HexFormat.of().formatHex(d.digest());
        } catch(NoSuchAlgorithmException ex) {throw new IllegalStateException(ex);}
    }
    private static void number(MessageDigest d,int n){d.update(ByteBuffer.allocate(4).putInt(n).array());}
    private static void string(MessageDigest d,String s){
        byte[] bytes=s.getBytes(StandardCharsets.UTF_8);
        number(d,bytes.length);d.update(bytes);
    }
}
