package dev.voidvisual.core;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.function.Consumer;

public final class EventBus {
    private final IdentityHashMap<Class<?>, Consumer<Object>[]> map = new IdentityHashMap<>();

    @SuppressWarnings("unchecked")
    public <T> void subscribe(Class<T> type, Consumer<? super T> listener) {
        Consumer<Object>[] old = map.get(type);
        Consumer<Object>[] n = old == null ? new Consumer[1] : Arrays.copyOf(old, old.length + 1);
        n[n.length - 1] = (Consumer<Object>) (Consumer<?>) listener;
        map.put(type, n);
    }

    public void post(Object event) {
        Consumer<Object>[] a = map.get(event.getClass());
        if (a == null) return;
        for (int i = 0; i < a.length; i++) a[i].accept(event);
    }
}
