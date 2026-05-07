package com.rika.che.utils.valueHolder;

import java.util.BitSet;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.rika.che.utils.Strings2;

public class ValueHolderMeta {

    private static final int MIN_REDUNDANT_THRESHOLD = 5;
    private static final int DEFAULT_VALUE_HOLDER_PROPERTY_SIZE = 20;
    private static final FieldMeta NON_EXIST_FIELD_META = FieldMeta.of(null, -1);

    private Map<String, FieldMeta> fieldMetaMap;
    private final BitSet fieldUsedIndexBitSet;
    private int threshold;
    private int resizeCount = 0;
    private boolean fromClass;

    public ValueHolderMeta() {
        this(DEFAULT_VALUE_HOLDER_PROPERTY_SIZE);
    }

    public ValueHolderMeta(int expectedSize) {
        fieldMetaMap = new LinkedHashMap<>((int)(expectedSize / 0.75f) + 1);
        threshold = expectedSize + MIN_REDUNDANT_THRESHOLD;
        fieldUsedIndexBitSet = new BitSet(threshold);
    }

    ValueHolderMeta(int expectedSize, boolean fromClass) {
        this(expectedSize);
        this.fromClass = fromClass;
    }

    ValueHolderMeta(Map<String, FieldMeta> fieldMetaMap, int threshold) {
        this.fieldMetaMap = fieldMetaMap;
        this.threshold = threshold;
        fieldUsedIndexBitSet = new BitSet(threshold);
        setFieldIndexUsed(fieldMetaMap);
    }

    private void setFieldIndexUsed(Map<String, FieldMeta> fieldMetaMap) {
        for (Map.Entry<String, FieldMeta> fieldMetaEntry : fieldMetaMap.entrySet()) {
            fieldUsedIndexBitSet.set(fieldMetaEntry.getValue().getIndex());
        }
    }

    public boolean containsField(String field) {
        return fieldMetaMap.containsKey(field);
    }

    public void addProperty(String field, Class<?> type) {
        checkProperty(field, type);
        if (fieldMetaMap.size() >= threshold) {
            resize();
        }
        int unusedIndex = fieldUsedIndexBitSet.nextClearBit(0);
        fieldMetaMap.put(field, FieldMeta.of(getType(type), unusedIndex));
        fieldUsedIndexBitSet.set(unusedIndex);
    }

    public ValueHolder generate() {
        Object[] values = new Object[threshold];
        return new ValueHolder(this, values);
    }

    public ValueHolder generate(ValueHolder... valueHolders) {
        Object[] values = new Object[threshold];
        ValueHolder generate = new ValueHolder(this, values);
        for (ValueHolder valueHolder : valueHolders) {
            generate.setValueFrom(valueHolder);
        }
        return generate;
    }

    public void addFieldFrom(ValueHolderMeta valueHolderMeta) {
        if (valueHolderMeta == null) return;
        for (String field : valueHolderMeta.obtainFields()) {
            if (containsField(field)) {
                Class<?> addType = valueHolderMeta.obtainFieldType(field);
                Class<?> originType = obtainFieldType(field);
                if (!Objects.equals(originType, addType)) {
                    throw new IllegalArgumentException(Strings2.format("field '{}' is already exist and type is not compatible," +
                            "exist:{}, now:{}", field, originType, addType));
                }
            } else {
                addProperty(field, valueHolderMeta.obtainFieldType(field));
            }
        }
    }

    ValueHolder generate(Map<String, Object> valueMap) {
        return generate(Collections.singletonList(valueMap));
    }

    ValueHolder generate(List<Map<String, Object>> valueMaps) {
        ValueHolder v = this.generate();
        for (Map<String, Object> valueMap : valueMaps) {
            for (Map.Entry<String, Object> fieldEntry : valueMap.entrySet()) {
                String field = fieldEntry.getKey();
                if (containsField(field)) {
                    v.setValue(field, fieldEntry.getValue());
                }
            }
        }
        return v;
    }

    void removeField(String field) {
        FieldMeta fieldMeta = fieldMetaMap.get(field);
        fieldUsedIndexBitSet.clear(fieldMeta.getIndex());
        fieldMetaMap.remove(field);
    }

    Object[] provideValues() {
        return new Object[threshold];
    }

    int obtainResizeCount() {
        return resizeCount;
    }

    private void resize() {
        if (resizeCount <= 2) {
            threshold += MIN_REDUNDANT_THRESHOLD;
        } else if (threshold < 300) {
            threshold <<= 1;
        } else {
            threshold += 20;
        }
        resizeCount++;
    }

    boolean isFromClass() {
        return fromClass;
    }

    Class<?> getType(Class<?> type) {
        if (type.isPrimitive()) {
            switch (type.getSimpleName()) {
                case "boolean": return Boolean.class;
                case "int": return Integer.class;
                case "long": return Long.class;
                case "double": return Double.class;
                case "short": return Short.class;
                case "float": return Float.class;
                case "byte": return Byte.class;
                case "char": return Character.class;
                default: throw new IllegalArgumentException("can not support for type:" + type.getSimpleName());
            }
        }
        return type;
    }

    int obtainThreshold() {
        return threshold;
    }

    int obtainFieldIndex(String field) {
        return fieldMetaMap.getOrDefault(field, NON_EXIST_FIELD_META).getIndex();
    }

    Class<?> obtainFieldType(String field) {
        return fieldMetaMap.getOrDefault(field, NON_EXIST_FIELD_META).getType();
    }

    Map<String, Class<?>> obtainFieldTypeMap() {
        Map<String, Class<?>> result = new LinkedHashMap<>();
        fieldMetaMap.forEach((key, value) -> result.put(key, value.getType()));
        return result;
    }

    Map<String, FieldMeta> obtainFieldMetaMap() {
        return cloneFieldMetaMap(fieldMetaMap);
    }

    void modifyFieldType(String field, Class<?> type) {
        if (!containsField(field)) {
            throw new IllegalArgumentException("替换的字段不存在,field:" + field);
        }
        FieldMeta fieldMeta = fieldMetaMap.get(field);
        fieldMeta.modifyType(type);
    }

    void changeFieldMetaMap(Map<String, FieldMeta> fieldMetaMap) {
        if (this.fieldMetaMap.size() != fieldMetaMap.size()) {
            throw new IllegalArgumentException("新的fieldMetaMap的size必须与原fieldMetaMap的相同");
        }
        fieldUsedIndexBitSet.clear();
        this.fieldMetaMap = fieldMetaMap;
        setFieldIndexUsed(this.fieldMetaMap);
    }

    Set<String> obtainFields() {
        return fieldMetaMap.keySet();
    }

    @Override
    public int hashCode() {
        return Objects.hash(fieldMetaMap, threshold);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ValueHolderMeta target = (ValueHolderMeta) o;
        Map<String, FieldMeta> sourceMetaMap = this.obtainFieldMetaMap();
        Map<String, FieldMeta> targetMetaMap = target.obtainFieldMetaMap();
        if (sourceMetaMap.size() != targetMetaMap.size()) return false;
        for (Map.Entry<String, FieldMeta> fieldMetaEntry : sourceMetaMap.entrySet()) {
            FieldMeta sourceFieldMeta = fieldMetaEntry.getValue();
            FieldMeta targetFieldMeta = targetMetaMap.get(fieldMetaEntry.getKey());
            if (targetFieldMeta == null || !Objects.equals(sourceFieldMeta, targetFieldMeta)) return false;
        }
        return threshold == target.threshold;
    }

    void checkProperty(String field, Class<?> type) {
        if (containsField(field)) {
            throw new IllegalArgumentException("已存在该字段，无法重复添加:\"" + field + "\"");
        }
        Objects.requireNonNull(type, "property type can not be null");
    }

    private static LinkedHashMap<String, FieldMeta> cloneFieldMetaMap(Map<String, FieldMeta> fieldMetaMap) {
        LinkedHashMap<String, FieldMeta> cloned = new LinkedHashMap<>();
        for (Map.Entry<String, FieldMeta> entry : fieldMetaMap.entrySet()) {
            FieldMeta fm = entry.getValue();
            cloned.put(entry.getKey(), new FieldMeta(fm.getType(), fm.getIndex()));
        }
        return cloned;
    }

    static class FieldMeta {
        private Class<?> type;
        private int index;

        FieldMeta(Class<?> type, int index) {
            this.type = type;
            this.index = index;
        }

        Class<?> getType() {
            return type;
        }

        int getIndex() {
            return index;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            FieldMeta fieldMeta = (FieldMeta) o;
            return index == fieldMeta.index && Objects.equals(type, fieldMeta.type);
        }

        void modifyType(Class<?> type) {
            this.type = type;
        }

        @Override
        public int hashCode() {
            return Objects.hash(type, index);
        }

        static FieldMeta of(Class<?> type, int index) {
            return new FieldMeta(type, index);
        }
    }
}
