package com.rika.che.utils.collection;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public final class MapUtils {

    private MapUtils() {}

    public static <SK, TK, V> Map<TK, V> transformKey(Map<SK, V> map, Function<SK, TK> function) {
        if (map == null) return null;
        Map<TK, V> result = (map instanceof LinkedHashMap) ? new LinkedHashMap<>() : new java.util.HashMap<>();
        map.forEach((key, value) -> result.put(function.apply(key), value));
        return result;
    }

    public static <K, SV, TV> Map<K, TV> transformValue(Map<K, SV> map, Function<SV, TV> function) {
        if (map == null) return null;
        Map<K, TV> result = (map instanceof LinkedHashMap) ? new LinkedHashMap<>() : new java.util.HashMap<>();
        map.forEach((key, value) -> result.put(key, function.apply(value)));
        return result;
    }

    public static <SK, TK, SV, TV> Map<TK, TV> transformEntry(Map<SK, SV> map,
            Function<Map.Entry<SK, SV>, TK> keyFunction,
            Function<Map.Entry<SK, SV>, TV> valueFunction) {
        if (map == null) return null;
        Map<TK, TV> result = (map instanceof LinkedHashMap) ? new LinkedHashMap<>() : new java.util.HashMap<>();
        map.entrySet().forEach(entry -> result.put(keyFunction.apply(entry), valueFunction.apply(entry)));
        return result;
    }
}
