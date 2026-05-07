package com.rika.che.utils;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class Streams2 {

    private Streams2() {
    }

    public static <T> List<T> filter(Collection<T> unfiltered, Predicate<T> predicate) {
        return unfiltered.stream().filter(predicate).collect(Collectors.toList());
    }

    public static <T> Set<T> filterToSet(Collection<T> unfiltered, Predicate<T> predicate) {
        return unfiltered.stream().filter(predicate).collect(Collectors.toSet());
    }

    public static <T> boolean anyMatch(Collection<T> toBeTested, Predicate<T> predicate) {
        return toBeTested.stream().anyMatch(predicate);
    }

    public static <T> boolean anyMatch(T[] toBeTested, Predicate<T> predicate) {
        return Arrays.stream(toBeTested).anyMatch(predicate);
    }

    public static <T> boolean noneMatch(Collection<T> toBeTested, Predicate<T> predicate) {
        return toBeTested.stream().noneMatch(predicate);
    }

    public static <T> boolean noneMatch(T[] toBeTested, Predicate<T> predicate) {
        return Arrays.stream(toBeTested).noneMatch(predicate);
    }

    public static <T> boolean allMatch(Collection<T> toBeTested, Predicate<T> predicate) {
        return toBeTested.stream().allMatch(predicate);
    }

    public static <T> boolean allMatch(T[] toBeTested, Predicate<T> predicate) {
        return Arrays.stream(toBeTested).allMatch(predicate);
    }

    public static <T> List<T> concat(Collection<T> a, Collection<T> b) {
        return Stream.concat(a.stream(), b.stream()).collect(Collectors.toList());
    }

    public static String join(Collection<Long> src, String delimiter) {
        return src.stream().map(Object::toString).collect(Collectors.joining(delimiter));
    }

    public static <T> List<T> reject(Collection<T> unfiltered, Predicate<T> predicate) {
        return filter(unfiltered, predicate.negate());
    }

    public static <T> List<T> distinct(Collection<T> duplicates) {
        return duplicates.stream().distinct().collect(Collectors.toList());
    }

    public static <T> List<T> distinctBy(Collection<T> duplicates, Function<? super T, ?> keyFunction) {
        return duplicates.stream().filter(distinctByKey(keyFunction)).collect(Collectors.toList());
    }

    public static <F, T> List<T> map(Collection<F> from, Function<? super F, T> mapper) {
        return from.stream().map(mapper).collect(Collectors.toList());
    }

    public static <F, T> List<T> mapNotNull(Collection<F> from, Function<? super F, T> mapper) {
        return from.stream().map(mapper).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public static <F, T> List<T> flatMap(Collection<F> from, Function<? super F, ? extends Collection<? extends T>> mapper) {
        return from.stream().map(mapper).flatMap(Collection::stream).collect(Collectors.toList());
    }

    public static <T> List<T> flatMap(Collection<List<T>> from) {
        return from.stream().flatMap(List::stream).collect(Collectors.toList());
    }

    public static <T> Set<T> flatMapAsSet(Collection<List<T>> from) {
        return from.stream().flatMap(List::stream).collect(Collectors.toSet());
    }

    public static <F, T> List<T> map(F[] from, Function<? super F, T> mapper) {
        return Arrays.stream(from).map(mapper).collect(Collectors.toList());
    }

    public static <F, T> Set<T> mapAsSet(F[] from, Function<? super F, T> mapper) {
        return Arrays.stream(from).map(mapper).collect(Collectors.toSet());
    }

    public static <F, T> Set<T> mapAsSet(Collection<F> from, Function<? super F, T> mapper) {
        return from.stream().map(mapper).collect(Collectors.toSet());
    }

    public static <K, V, F> Map<K, V> toMap(Collection<F> from, Function<F, K> keyMapper, Function<F, V> valueMapper) {
        return from.stream().collect(Collectors.toMap(keyMapper, valueMapper));
    }

    public static <K, V, F> Map<K, V> toMap(Collection<F> from, Function<F, K> keyMapper, Function<F, V> valueMapper, boolean allowNullValue) {
        if (allowNullValue) {
            Map<K, V> map = new LinkedHashMap<>();
            from.forEach(t -> map.put(keyMapper.apply(t), valueMapper.apply(t)));
            return map;
        }
        return toMap(from, keyMapper, valueMapper);
    }

    public static <K, T> Map<K, List<T>> groupingBy(Collection<T> list, Function<? super T, ? extends K> classifier) {
        return list.stream().collect(Collectors.groupingBy(classifier, Collectors.toList()));
    }

    public static <K, T> Map<K, List<T>> groupingBy(Collection<T> list, Function<? super T, ? extends K> classifier, boolean allowNullKey) {
        if (allowNullKey) {
            Map<K, List<T>> groupMap = new LinkedHashMap<>();
            for (T t : list) {
                K key = classifier.apply(t);
                groupMap.computeIfAbsent(key, k -> new ArrayList<>()).add(t);
            }
            return groupMap;
        }
        return groupingBy(list, classifier);
    }

    public static <K, T> Map<K, List<T>> groupingBy(T[] array, Function<? super T, ? extends K> classifier) {
        return Arrays.stream(array).collect(Collectors.groupingBy(classifier, Collectors.toList()));
    }

    public static <S> Double sumDouble(Collection<S> src, Function<S, Double> valueFn) {
        return src.stream().map(valueFn).reduce(0.0, Double::sum);
    }

    private static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Set<Object> seen = new LinkedHashSet<>();
        return t -> seen.add(keyExtractor.apply(t));
    }

    public static <K, V> Map<K, V> zipToMap(List<K> keys, List<V> values) {
        Map<K, V> map = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(keys.size(), values.size()); i++) {
            map.put(keys.get(i), values.get(i));
        }
        return map;
    }

    public static <K, V> Map<K, V> pick(Map<K, V> from, Collection<K> keys) {
        Map<K, V> result = new LinkedHashMap<>();
        for (K key : keys) {
            if (from.containsKey(key)) {
                result.put(key, from.get(key));
            }
        }
        return result;
    }

    public static <F, T> List<T> mapWithIndex(List<F> from, BiFunction<? super F, Integer, T> mapper) {
        return IntStream.range(0, from.size()).mapToObj(i -> mapper.apply(from.get(i), i)).collect(Collectors.toList());
    }

    public static <T> BinaryOperator<T> throwingMerger() {
        return (u, v) -> {
            throw new IllegalStateException(String.format("Duplicate key %s", u));
        };
    }

    public static <T, K> List<T> mergeAndDistinct(List<T> list1, List<T> list2, Function<T, K> keyExtractor) {
        return new ArrayList<>(Stream.concat(list1.stream(), list2.stream())
                .collect(Collectors.toMap(
                        keyExtractor,
                        Function.identity(),
                        (oldVal, newVal) -> oldVal,
                        LinkedHashMap::new))
                .values());
    }
}
