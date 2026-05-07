package com.rika.che.utils.calculate2;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.rika.che.utils.Strings2;

public class ValueHolderMetaUtils {

    private static final Map<Map.Entry<Class<?>, Boolean>, ValueHolderMeta> VALUE_HOLDER_META_CACHE = new ConcurrentHashMap<>();

    private ValueHolderMetaUtils() {
    }

    static ValueHolderMeta clone(ValueHolderMeta valueHolderMeta) {
        Map<String, ValueHolderMeta.FieldMeta> clonedFieldMetaMap = valueHolderMeta.obtainFieldMetaMap();
        int threshold = valueHolderMeta.obtainThreshold();
        return new ValueHolderMeta(clonedFieldMetaMap, threshold);
    }

    static LinkedHashMap<String, ValueHolderMeta.FieldMeta> cloneFieldMetaMap(Map<String, ValueHolderMeta.FieldMeta> fieldMetaMap) {
        LinkedHashMap<String, ValueHolderMeta.FieldMeta> clonedFieldMetaMap = new LinkedHashMap<>();
        for (Map.Entry<String, ValueHolderMeta.FieldMeta> fieldMetaEntry : fieldMetaMap.entrySet()) {
            String field = fieldMetaEntry.getKey();
            ValueHolderMeta.FieldMeta fieldMeta = fieldMetaEntry.getValue();
            clonedFieldMetaMap.put(field, new ValueHolderMeta.FieldMeta(fieldMeta.getType(), fieldMeta.getIndex()));
        }
        return clonedFieldMetaMap;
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
        try {
            Map<String, Object> valueMap = new LinkedHashMap<>();
            PropertyDescriptor[] propertyDescriptors = Introspector.getBeanInfo(bean.getClass()).getPropertyDescriptors();
            for (PropertyDescriptor pd : propertyDescriptors) {
                Method getter = pd.getReadMethod();
                Method setter = pd.getWriteMethod();
                if (getter == null || setter == null) continue;
                String fieldName = pd.getName();
                if ("class".equals(fieldName)) continue;
                try {
                    Object value = getter.invoke(bean);
                    String key = snakeCase ? Strings2.camelToUnderscore(fieldName) : fieldName;
                    valueMap.put(key, value);
                } catch (Exception ignored) {
                }
            }
            return valueMap;
        } catch (IntrospectionException e) {
            throw new RuntimeException(e);
        }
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
        try {
            List<Field> allFields = getAllField(clazz);
            ValueHolderMeta valueHolderMeta = new ValueHolderMeta(allFields.size(), true);
            PropertyDescriptor[] propertyDescriptors = Introspector.getBeanInfo(clazz).getPropertyDescriptors();
            Map<String, PropertyDescriptor> fieldNameDescriptorMap = new HashMap<>();
            for (PropertyDescriptor pd : propertyDescriptors) {
                fieldNameDescriptorMap.put(pd.getName(), pd);
            }
            for (Field field : allFields) {
                PropertyDescriptor pd = fieldNameDescriptorMap.get(field.getName());
                if (pd == null) continue;
                Method getter = pd.getReadMethod();
                Method setter = pd.getWriteMethod();
                String fieldName = pd.getName();
                if (getter == null || setter == null) continue;
                if (snakeCase) {
                    valueHolderMeta.addProperty(Strings2.camelToUnderscore(fieldName), getter.getReturnType());
                } else {
                    valueHolderMeta.addProperty(fieldName, getter.getReturnType());
                }
            }
            return valueHolderMeta;
        } catch (IntrospectionException e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("DuplicatedCode")
    private static List<Field> getAllField(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        Set<String> existFields = new HashSet<>();
        while (clazz != null) {
            for (Field field : clazz.getDeclaredFields()) {
                if (!existFields.contains(field.getName())) {
                    existFields.add(field.getName());
                    fields.add(field);
                }
            }
            clazz = clazz.getSuperclass();
        }
        return fields;
    }
}
