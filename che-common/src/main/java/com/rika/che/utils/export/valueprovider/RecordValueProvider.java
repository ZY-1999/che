package com.rika.che.utils.export.valueprovider;

import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class RecordValueProvider implements ValueProvider {

    private static final Map<Class<?>, Map<String, Method>> CLASS_ACCESSOR_CACHE = new ConcurrentHashMap<>();

    private final Object record;
    private final Map<String, Method> accessorMap;

    public RecordValueProvider(Object record) {
        if (!record.getClass().isRecord()) {
            throw new IllegalArgumentException("Object is not a record: " + record.getClass().getName());
        }
        this.record = record;
        this.accessorMap = CLASS_ACCESSOR_CACHE.computeIfAbsent(record.getClass(), RecordValueProvider::resolveAccessors);
    }

    @Override
    public Object getValue(String key) {
        Method accessor = accessorMap.get(key);
        if (accessor == null) {
            return null;
        }
        try {
            return accessor.invoke(record);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke accessor for key: " + key, e);
        }
    }

    @Override
    public Object getSource() {
        return record;
    }

    private static Map<String, Method> resolveAccessors(Class<?> clazz) {
        Map<String, Method> accessors = new ConcurrentHashMap<>();
        for (RecordComponent component : clazz.getRecordComponents()) {
            accessors.put(component.getName(), component.getAccessor());
        }
        return accessors;
    }
}
