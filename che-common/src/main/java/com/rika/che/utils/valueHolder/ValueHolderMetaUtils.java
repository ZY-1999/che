package com.rika.che.utils.valueHolder;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.rika.che.utils.Strings2;
import com.rika.che.utils.bean.BeanAccessor;

public class ValueHolderMetaUtils {

    private static final Map<Map.Entry<Class<?>, Boolean>, ValueHolderMeta> VALUE_HOLDER_META_CACHE = new ConcurrentHashMap<>();

    private ValueHolderMetaUtils() {
    }

    static ValueHolderMeta clone(ValueHolderMeta valueHolderMeta) {
        Map<String, ValueHolderMeta.FieldMeta> clonedFieldMetaMap = valueHolderMeta.obtainFieldMetaMap();
        int threshold = valueHolderMeta.obtainThreshold();
        return new ValueHolderMeta(clonedFieldMetaMap, threshold);
    }

    static ValueHolderMeta obtainValueHolderMetaForMerge(List<ValueHolderMeta> valueHolderMetas, Set<String> mergeFields) {
        Map<String, Class<?>> mergedFieldTypeMap = new HashMap<>();
        ValueHolderMeta mergedValueHolderMeta = new ValueHolderMeta();
        for (ValueHolderMeta valueHolderMeta : valueHolderMetas) {
            Map<String, Class<?>> fieldTypeMap = valueHolderMeta.obtainFieldTypeMap();
            for (Map.Entry<String, Class<?>> fieldTypeEntry : fieldTypeMap.entrySet()) {
                String field = fieldTypeEntry.getKey();
                Class<?> fieldType = fieldTypeEntry.getValue();
                if (mergeFields.contains(field)) {
                    if (mergedFieldTypeMap.containsKey(field)) {
                        if (mergedFieldTypeMap.get(field) != fieldType) {
                            throw new IllegalArgumentException(Strings2.format("同一个merge key字段出现两种类型, field:{}, one:{}, another:{}", field, mergedFieldTypeMap.get(field), fieldType));
                        }
                    } else {
                        mergedFieldTypeMap.put(field, fieldType);
                    }
                } else {
                    Class<?> existType = mergedFieldTypeMap.get(field);
                    if (existType != null && !fieldType.equals(mergedFieldTypeMap.get(field))) {
                        if (Object.class.equals(existType) || Object.class.equals(fieldType)) {
                            mergedFieldTypeMap.put(field, Object.class.equals(existType) ? fieldType : existType);
                        } else {
                            throw new IllegalArgumentException(Strings2.format("同一个非merge key字段出现两种类型, field:{}, one:{}, another:{}", field, mergedFieldTypeMap.get(field), fieldType));
                        }
                    } else {
                        mergedFieldTypeMap.put(field, fieldType);
                    }
                }
            }
        }
        mergedFieldTypeMap.forEach(mergedValueHolderMeta::addProperty);
        return mergedValueHolderMeta;
    }

    static ValueHolderMeta fromFieldTypeMap(Map<String, Class<?>> fieldTypeMap) {
        ValueHolderMeta valueHolderMeta = new ValueHolderMeta(fieldTypeMap.size());
        for (Map.Entry<String, Class<?>> fieldTypeEntry : fieldTypeMap.entrySet()) {
            valueHolderMeta.addProperty(fieldTypeEntry.getKey(), fieldTypeEntry.getValue());
        }
        return valueHolderMeta;
    }

    static void putFieldTypeMap(ValueHolderMeta valueHolderMeta, Map<String, Class<?>> fieldTypeMap) {
        for (Map.Entry<String, Class<?>> fieldTypeEntry : fieldTypeMap.entrySet()) {
            if (!valueHolderMeta.containsField(fieldTypeEntry.getKey())) {
                valueHolderMeta.addProperty(fieldTypeEntry.getKey(), fieldTypeEntry.getValue());
            }
        }
    }

    static ValueHolderMeta fromValueMap(Map<String, Object> valueMap) {
        ValueHolderMeta valueHolderMeta = new ValueHolderMeta(valueMap.size());
        for (String field : valueMap.keySet()) {
            Object value = valueMap.get(field);
            if (value != null) {
                valueHolderMeta.addProperty(field, value.getClass());
            } else {
                valueHolderMeta.addProperty(field, Object.class);
            }
        }
        return valueHolderMeta;
    }

    static Map<String, Object> beanToMap(Object bean, boolean snakeCase) {
        Map<String, Method> accessors = BeanAccessor.accessors(bean.getClass());
        Map<String, Object> valueMap = new LinkedHashMap<>();
        for (Map.Entry<String, Method> entry : accessors.entrySet()) {
            try {
                Object value = entry.getValue().invoke(bean);
                String key = snakeCase ? Strings2.camelToUnderscore(entry.getKey()) : entry.getKey();
                valueMap.put(key, value);
            } catch (Exception ignored) {
            }
        }
        return valueMap;
    }

    static ValueHolderMeta createValueHolderMetaByClazz(Class<?> clazz, boolean snakeCase) {
        Map.Entry<Class<?>, Boolean> key = Map.entry(clazz, snakeCase);
        ValueHolderMeta valueHolderMeta = VALUE_HOLDER_META_CACHE.get(key);
        if (valueHolderMeta == null) {
            synchronized (ValueHolderMetaUtils.class) {
                valueHolderMeta = VALUE_HOLDER_META_CACHE.get(key);
                if (valueHolderMeta == null) {
                    valueHolderMeta = buildValueHolderMeta(clazz, snakeCase);
                    VALUE_HOLDER_META_CACHE.put(key, valueHolderMeta);
                }
            }
        }
        return valueHolderMeta;
    }

    private static ValueHolderMeta buildValueHolderMeta(Class<?> clazz, boolean snakeCase) {
        Map<String, Method> accessors = BeanAccessor.accessors(clazz);
        ValueHolderMeta valueHolderMeta = new ValueHolderMeta(accessors.size(), true);
        for (Map.Entry<String, Method> entry : accessors.entrySet()) {
            String fieldName = snakeCase ? Strings2.camelToUnderscore(entry.getKey()) : entry.getKey();
            valueHolderMeta.addProperty(fieldName, entry.getValue().getReturnType());
        }
        return valueHolderMeta;
    }
}
