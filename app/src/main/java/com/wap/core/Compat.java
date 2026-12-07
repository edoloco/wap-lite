package com.wap.core;
import java.util.Collection; import java.util.Iterator; import java.util.Map;
/** Lo que Android 2.3 no trae de Java 8 (removeIf, computeIfAbsent): versiones simples que hacen lo mismo. */
public final class Compat {
    private Compat() {}
    public interface Pred<T> { boolean test(T t); }
    public interface Make<K, V> { V make(K k); }
    public interface IntOp { int apply(int a, int b); }
    public static <T> boolean removeIf(Collection<T> c, Pred<? super T> p) { boolean any = false; for (Iterator<T> it = c.iterator(); it.hasNext(); ) if (p.test(it.next())) { it.remove(); any = true; } return any; }
    public static <K, V> V computeIfAbsent(Map<K, V> m, K k, Make<? super K, ? extends V> f) { V v = m.get(k); if (v == null) { v = f.make(k); m.put(k, v); } return v; }
}
