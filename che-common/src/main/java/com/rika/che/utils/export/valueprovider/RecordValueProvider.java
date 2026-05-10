package com.rika.che.utils.export.valueprovider;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.rika.che.utils.bean.BeanAccessor;

public class RecordValueProvider implements ValueProvider {

    private final Object record;
    private final Map<String, Method> accessorMap;

    public RecordValueProvider(Object record) {
        if (!record.getClass().isRecord()) {
            throw new IllegalArgumentException("Object is not a record: " + record.getClass().getName());
        }
        this.record = record;
        this.accessorMap = BeanAccessor.accessors(record.getClass());
    }

    @Override
    @Nullable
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
}
