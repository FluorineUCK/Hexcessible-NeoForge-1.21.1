package dev.tizu.hexcessible.interop;

import java.util.function.BiConsumer;

/** Selects exactly one post-append pattern destination and preserves its index. */
public final class PatternSubmissionRouter {
    private PatternSubmissionRouter() {
    }

    public enum Route {
        CALLBACK,
        FALLBACK
    }

    public static <T> Route submit(T pattern, int appendedSize,
            BiConsumer<T, Integer> callback, BiConsumer<T, Integer> fallback) {
        if (appendedSize <= 0)
            throw new IllegalArgumentException("appendedSize must include the submitted pattern");
        var index = appendedSize - 1;
        if (callback != null) {
            callback.accept(pattern, index);
            return Route.CALLBACK;
        }
        fallback.accept(pattern, index);
        return Route.FALLBACK;
    }
}
