package com.rika.che.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.jspecify.annotations.Nullable;

public final class Future2 {

    private Future2() {
    }

    public static <T> T waitDone(Future<T> future) {
        return waitDone(future, null, null);
    }

    public static <T> T waitDone(Future<T> future, @Nullable Integer timeout, @Nullable TimeUnit unit) {
        List<T> results = waitAllDone(Collections.singletonList(future), timeout, unit);
        return results.get(0);
    }

    public static <T> List<T> waitAllDone(Iterable<Future<T>> futures) {
        return waitAllDone(futures, null, null);
    }

    public static <T> List<T> waitAllDoneFlat(Iterable<Future<List<T>>> futures) {
        return Streams2.flatMap(waitAllDone(futures, null, null));
    }

    public static <T> List<T> waitAllDone(Iterable<Future<T>> futures, @Nullable Integer timeout, @Nullable TimeUnit unit) {
        List<T> resultList = new ArrayList<>();
        for (Future<T> future : futures) {
            try {
                T t;
                if (timeout != null) {
                    t = future.get(timeout.longValue(), Objects.requireNonNull(unit));
                } else {
                    t = future.get();
                }
                resultList.add(t);
            } catch (Throwable e) {
                Throwable rootCause = getRootCause(e);
                sneakyThrow(rootCause);
            }
        }
        return resultList;
    }

    public static void waitAllDoneVoid(List<? extends Future<?>> futures) {
        waitAllDoneVoid(futures, null, null);
    }

    public static void waitAllDoneVoid(List<? extends Future<?>> futures, @Nullable Integer timeout, @Nullable TimeUnit unit) {
        for (Future<?> future : futures) {
            try {
                if (timeout != null) {
                    future.get(timeout.longValue(), Objects.requireNonNull(unit));
                } else {
                    future.get();
                }
            } catch (Throwable e) {
                sneakyThrow(getRootCause(e));
            }
        }
    }

    private static Throwable getRootCause(Throwable t) {
        Throwable cause = t.getCause();
        while (cause != null && cause != t) {
            t = cause;
            cause = t.getCause();
        }
        return t;
    }

    @SuppressWarnings("unchecked")
    private static <E extends Throwable> void sneakyThrow(Throwable e) throws E {
        throw (E) e;
    }
}
