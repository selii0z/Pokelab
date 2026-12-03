package io.github.selii0z.pokelab.energy;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
/** Short-lived read memo for a single topology traversal. Never retain across transfers or ticks. */
public final class TraversalMemo<K,V> {
    private final Map<K,V> values=new HashMap<>();
    private final Function<K,V> reader;
    public TraversalMemo(Function<K,V> reader){this.reader=reader;}
    public V get(K key){return values.computeIfAbsent(key,reader);}
}
