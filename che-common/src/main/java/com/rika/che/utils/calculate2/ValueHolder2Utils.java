package com.rika.che.utils.calculate2;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import com.rika.che.utils.Strings2;

@SuppressWarnings("DuplicatedCode")
public class ValueHolder2Utils {

    private ValueHolder2Utils() {
    }

    public static ValueHolder2 from(Object source) {
        return from(source, false);
    }

    public static ValueHolder2 from(Object source, boolean snakeCase) {
        if (source instanceof ValueHolder2) return (ValueHolder2) source;
        ValueHolderMeta meta = ValueHolderMetaUtils.createValueHolderMetaByClazz(source.getClass(), snakeCase);
        Map<String, Object> valueMap = ValueHolderMetaUtils.beanToMap(source, snakeCase);
        return meta.generate(valueMap);
    }

    public static ValueHolder2 fromMap(Map<String, Object> valueMap) {
        ValueHolderMeta valueHolderMeta = ValueHolderMetaUtils.fromValueMap(valueMap);
        return valueHolderMeta.generate(valueMap);
    }

    public static ValueHolder2 clone(ValueHolder2 source) {
        if (source == null) return null;
        Map<String, Object> values = source.values();
        ValueHolderMeta clonedMeta = ValueHolderMetaUtils.clone(source.obtainValueHolderMeta());
        return clonedMeta.generate(values);
    }

    public static List<ValueHolder2> clone(List<ValueHolder2> sources) {
        if (sources == null) return null;
        List<ValueHolder2> cloned = new ArrayList<>(sources.size());
        for (ValueHolder2 source : sources) {
            cloned.add(clone(source));
        }
        return cloned;
    }

    public static <T> void addField(List<ValueHolder2> valueHolders, String field, Class<T> type, T value) {
        Objects.requireNonNull(valueHolders);
        Objects.requireNonNull(field);
        Objects.requireNonNull(type);
        if (valueHolders.isEmpty()) return;
        alignValueHolderMeta(valueHolders);
        ValueHolderMeta firstMeta = valueHolders.get(0).obtainValueHolderMeta();
        firstMeta.addProperty(field, type);
        for (ValueHolder2 valueHolder : valueHolders) {
            valueHolder.resizeIfNeed();
        }
        if (value != null) {
            for (ValueHolder2 valueHolder : valueHolders) {
                valueHolder.setValue(field, value);
            }
        }
    }

    public static void addField(List<ValueHolder2> valueHolders, String field, Class<?> type) {
        addField(valueHolders, field, type, null);
    }

    public static void addField(List<ValueHolder2> valueHolders, List<String> fields, Class<?> type) {
        for (String field : fields) {
            addField(valueHolders, field, type);
        }
    }

    public static <T> void addField(List<ValueHolder2> valueHolders, Function<ValueHolder2, T> valueExtractor, String field, Class<T> type) {
        Objects.requireNonNull(valueHolders);
        Objects.requireNonNull(valueExtractor);
        Objects.requireNonNull(field);
        Objects.requireNonNull(type);
        if (valueHolders.isEmpty()) return;
        alignValueHolderMeta(valueHolders);
        ValueHolderMeta firstMeta = valueHolders.get(0).obtainValueHolderMeta();
        firstMeta.addProperty(field, type);
        for (ValueHolder2 valueHolder : valueHolders) {
            valueHolder.resizeIfNeed();
            T extractedValue = valueExtractor.apply(valueHolder);
            if (extractedValue != null) {
                valueHolder.setValue(field, extractedValue);
            }
        }
    }

    public static <T> void addField(List<ValueHolder2> valueHolders, Function<ValueHolder2, T> valueExtractor, List<String> fields, Class<T> type) {
        for (String field : fields) {
            addField(valueHolders, valueExtractor, field, type);
        }
    }

    public static void removeField(List<ValueHolder2> valueHolders, String field) {
        Objects.requireNonNull(valueHolders);
        Objects.requireNonNull(field);
        if (valueHolders.isEmpty()) return;
        alignValueHolderMeta(valueHolders);
        for (ValueHolder2 valueHolder : valueHolders) {
            valueHolder.obtainValueHolderMeta().removeField(field);
        }
    }

    public static void removeField(List<ValueHolder2> valueHolders, List<String> fields) {
        for (String field : fields) {
            removeField(valueHolders, field);
        }
    }

    public static <T> void replaceField(List<ValueHolder2> valueHolders, String field, Class<T> type, T value) {
        Objects.requireNonNull(valueHolders);
        Objects.requireNonNull(field);
        Objects.requireNonNull(type);
        if (valueHolders.isEmpty()) return;
        alignValueHolderMeta(valueHolders);
        ValueHolderMeta firstMeta = valueHolders.get(0).obtainValueHolderMeta();
        firstMeta.modifyFieldType(field, type);
        for (ValueHolder2 valueHolder : valueHolders) {
            valueHolder.setValue(field, value);
        }
    }

    public static <T> void replaceField(List<ValueHolder2> valueHolders, Function<ValueHolder2, T> valueExtractor, String field, Class<T> type) {
        Objects.requireNonNull(valueHolders);
        Objects.requireNonNull(valueExtractor);
        Objects.requireNonNull(field);
        Objects.requireNonNull(type);
        if (valueHolders.isEmpty()) return;
        alignValueHolderMeta(valueHolders);
        ValueHolderMeta firstMeta = valueHolders.get(0).obtainValueHolderMeta();
        firstMeta.modifyFieldType(field, type);
        for (ValueHolder2 valueHolder : valueHolders) {
            T extractedValue = valueExtractor.apply(valueHolder);
            if (extractedValue != null) {
                valueHolder.setValue(field, extractedValue);
            }
        }
    }

    public static boolean containsField(List<ValueHolder2> valueHolders, String field) {
        if (valueHolders == null || valueHolders.isEmpty()) return false;
        return valueHolders.get(0).containsField(field);
    }

    public static void sort(List<ValueHolder2> valueHolders, List<String> sortFields) {
        sort(valueHolders, sortFields, false);
    }

    public static void sort(List<ValueHolder2> valueHolders, List<String> sortFields, boolean reverse) {
        if (valueHolders == null || valueHolders.isEmpty()) return;
        if (sortFields == null || sortFields.isEmpty()) return;
        alignValueHolderMeta(valueHolders);
        Comparator<ValueHolder2> comparator = null;
        for (String sortField : sortFields) {
            Comparator<ValueHolder2> fieldComparator = reverse ? compareReverseOrder(sortField) : compareNaturalOrder(sortField);
            comparator = comparator == null ? fieldComparator : comparator.thenComparing(fieldComparator);
        }
        valueHolders.sort(comparator);
    }

    public static void sort(List<ValueHolder2> valueHolders, String field) {
        sort(valueHolders, List.of(field));
    }

    public static void reverseSort(List<ValueHolder2> valueHolders, List<String> sortFields) {
        sort(valueHolders, sortFields, true);
    }

    public static void reverseSort(List<ValueHolder2> valueHolders, String sortField) {
        reverseSort(valueHolders, List.of(sortField));
    }

    public static void transformField(List<ValueHolder2> valueHolders, Function<String, String> fieldTransformer) {
        if (valueHolders == null || valueHolders.isEmpty()) return;
        Objects.requireNonNull(fieldTransformer);
        alignValueHolderMeta(valueHolders);
        ValueHolderMeta oldMeta = valueHolders.get(0).obtainValueHolderMeta();
        Map<String, ValueHolderMeta.FieldMeta> oldFieldMetaMap = oldMeta.obtainFieldMetaMap();
        LinkedHashMap<String, ValueHolderMeta.FieldMeta> newFieldMetaMap = new LinkedHashMap<>();
        for (Map.Entry<String, ValueHolderMeta.FieldMeta> entry : oldFieldMetaMap.entrySet()) {
            String newField = fieldTransformer.apply(entry.getKey());
            ValueHolderMeta.FieldMeta oldFieldMeta = entry.getValue();
            newFieldMetaMap.put(newField, new ValueHolderMeta.FieldMeta(oldFieldMeta.getType(), oldFieldMeta.getIndex()));
        }
        oldMeta.changeFieldMetaMap(newFieldMetaMap);
    }

    public static void underscoreField(List<ValueHolder2> valueHolders) {
        transformField(valueHolders, Strings2::camelToUnderscore);
    }

    public static void camelField(List<ValueHolder2> valueHolders) {
        transformField(valueHolders, Strings2::underscoreToCamel);
    }

    public static ValueHolder2.MultiKey ofMultiKey(List<String> fields, ValueHolder2 valueHolder) {
        return new ValueHolder2.MultiKey(fields, valueHolder);
    }

    public static ValueHolder2.MultiKey ofMultiKeyNotNull(List<String> fields, ValueHolder2 valueHolder) {
        return new ValueHolder2.MultiKey(fields, valueHolder, true);
    }

    private static void alignValueHolderMeta(List<ValueHolder2> valueHolders) {
        alignValueHolderMeta(valueHolders, true);
    }

    private static void alignValueHolderMeta(List<ValueHolder2> valueHolders, boolean strict) {
        if (valueHolders == null || valueHolders.size() <= 1) return;
        ValueHolderMeta firstMeta = valueHolders.get(0).obtainValueHolderMeta();
        for (int i = 1; i < valueHolders.size(); i++) {
            ValueHolder2 valueHolder = valueHolders.get(i);
            ValueHolderMeta currentMeta = valueHolder.obtainValueHolderMeta();
            if (currentMeta != firstMeta) {
                if (strict && !currentMeta.equals(firstMeta)) {
                    throw new IllegalArgumentException(Strings2.format(
                            "ValueHolderMeta不一致, first:{}, current:{}", firstMeta.obtainFields(), currentMeta.obtainFields()));
                }
                valueHolder.provideValueHolderMeta(firstMeta);
                valueHolder.resizeIfNeed();
            }
        }
    }

    private static Comparator<ValueHolder2> compareNaturalOrder(String field) {
        return (a, b) -> {
            Comparable aVal = comparableExtractor(field).apply(a);
            Comparable bVal = comparableExtractor(field).apply(b);
            if (aVal == null && bVal == null) return 0;
            if (aVal == null) return 1;
            if (bVal == null) return -1;
            return aVal.compareTo(bVal);
        };
    }

    private static Comparator<ValueHolder2> compareReverseOrder(String field) {
        return (a, b) -> {
            Comparable aVal = comparableExtractor(field).apply(a);
            Comparable bVal = comparableExtractor(field).apply(b);
            if (aVal == null && bVal == null) return 0;
            if (aVal == null) return 1;
            if (bVal == null) return -1;
            return bVal.compareTo(aVal);
        };
    }

    @SuppressWarnings("unchecked")
    private static Function<ValueHolder2, Comparable> comparableExtractor(String field) {
        return vh -> (Comparable) vh.getValue(field);
    }
}
