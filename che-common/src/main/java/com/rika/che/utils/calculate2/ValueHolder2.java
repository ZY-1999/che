package com.rika.che.utils.calculate2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.rika.che.utils.Strings2;
import com.rika.che.utils.jackson.deserialize.ValueHolder2Deserializer;
import com.rika.che.utils.jackson.serializer.ValueHolder2Serializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonDeserialize(using = ValueHolder2Deserializer.class)
@JsonSerialize(using = ValueHolder2Serializer.class)
public class ValueHolder2 implements IValueHolder {

    private ValueHolderMeta valueHolderMeta;
    private Object[] values;

    ValueHolder2(ValueHolderMeta valueHolderMeta, Object[] values) {
        this.valueHolderMeta = valueHolderMeta;
        this.values = values;
    }

    public Object getValue(String field) {
        if (field == null) {
            return null;
        }
        return getSimpleValue(field);
    }

    private Object getSimpleValue(String field) {
        int index = valueHolderMeta.obtainFieldIndex(field);
        resizeIfNeed();
        if (index == -1) {
            return null;
        }
        return values[index];
    }

    @Override
    public List<String> getFields() {
        return new ArrayList<>(valueHolderMeta.obtainFields());
    }

    @SuppressWarnings("unchecked")
    public <T> T getValueAs(String field) {
        return (T) getValue(field);
    }

    public Class<?> getFieldType(String field) {
        return valueHolderMeta.obtainFieldType(field);
    }

    public void setValue(String field, Object value) {
        if (!containsField(field)) {
            throw new IllegalArgumentException(Strings2.format("没有此属性，请先使用ValueHolder2Utils#addField添加属性:{}", field));
        }
        if (value != null && !getFieldType(field).isAssignableFrom(value.getClass())) {
            throw new ClassCastException(value.getClass() + " cannot be cast to " + getFieldType(field) + ",field:" + field);
        }
        int index = valueHolderMeta.obtainFieldIndex(field);
        resizeIfNeed();
        values[index] = value;
    }

    public void setValueFrom(ValueHolder2 valueHolder) {
        for (String field : valueHolder.getFields()) {
            setValue(field, valueHolder.getValue(field));
        }
    }

    public boolean containsField(String field) {
        return valueHolderMeta.containsField(field);
    }

    ValueHolderMeta obtainValueHolderMeta() {
        return valueHolderMeta;
    }

    Object[] obtainValues() {
        return values;
    }

    void provideValueHolderMeta(ValueHolderMeta valueHolderMeta) {
        this.valueHolderMeta = valueHolderMeta;
    }

    void provideValues(Object[] values) {
        this.values = values;
    }

    void resizeIfNeed() {
        if (values.length < valueHolderMeta.obtainThreshold()) {
            Object[] resizedValues = valueHolderMeta.provideValues();
            System.arraycopy(values, 0, resizedValues, 0, values.length);
            values = resizedValues;
        }
    }

    public Set<String> fieldsSet() {
        return valueHolderMeta.obtainFields();
    }

    Map<String, Class<?>> getFieldTypeMap() {
        return valueHolderMeta.obtainFieldTypeMap();
    }

    @Override
    public String toString() {
        Set<String> fields = fieldsSet();
        StringBuilder sb = new StringBuilder();
        for (String field : fields) {
            sb.append(field).append(" -> ").append(getValue(field)).append(" : ").append(getFieldType(field).getSimpleName()).append("\n");
        }
        return sb.toString();
    }

    @Override
    public Map<String, Object> values() {
        Map<String, Object> values = new HashMap<>();
        for (String field : fieldsSet()) {
            values.put(field, getValue(field));
        }
        return values;
    }

    public static ValueHolder2 empty() {
        ValueHolderMeta valueHolderMeta = new ValueHolderMeta(0);
        return valueHolderMeta.generate();
    }

    public static class MultiKey {
        private final Object[] keys;

        MultiKey(List<String> fields, ValueHolder2 valueHolder) {
            this.keys = new Object[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                keys[i] = valueHolder.getValue(fields.get(i));
            }
        }

        MultiKey(List<String> fields, ValueHolder2 valueHolder, boolean disallowNullKey) {
            this.keys = new Object[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                String keyField = fields.get(i);
                Object value = valueHolder.getValue(keyField);
                if (disallowNullKey) {
                    Objects.requireNonNull(value, "key:" + keyField + " value is null");
                }
                keys[i] = value;
            }
        }

        Object getKey(int index) {
            return keys[index];
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            MultiKey multiKey = (MultiKey) o;
            return Arrays.equals(keys, multiKey.keys);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(keys);
        }
    }
}
