package com.rika.che.utils.bean;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class BeanAccessor {

    private static final Map<Class<?>, Map<String, Method>> ACCESSOR_CACHE = new ConcurrentHashMap<>();

    private BeanAccessor() {
    }

    public static Map<String, Method> accessors(Class<?> clazz) {
        return ACCESSOR_CACHE.computeIfAbsent(clazz, BeanAccessor::resolve);
    }

    private static Map<String, Method> resolve(Class<?> clazz) {
        if (clazz.isRecord()) {
            return resolveRecord(clazz);
        }
        return resolveBean(clazz);
    }

    private static Map<String, Method> resolveRecord(Class<?> clazz) {
        Map<String, Method> accessors = new ConcurrentHashMap<>();
        for (RecordComponent component : clazz.getRecordComponents()) {
            accessors.put(component.getName(), component.getAccessor());
        }
        return Collections.unmodifiableMap(accessors);
    }

    private static Map<String, Method> resolveBean(Class<?> clazz) {
        try {
            Map<String, Method> getters = new ConcurrentHashMap<>();
            for (PropertyDescriptor pd : Introspector.getBeanInfo(clazz).getPropertyDescriptors()) {
                if (pd.getReadMethod() != null && !"class".equals(pd.getName())) {
                    getters.put(pd.getName(), pd.getReadMethod());
                }
            }
            return Collections.unmodifiableMap(getters);
        } catch (IntrospectionException e) {
            throw new RuntimeException("Failed to introspect class: " + clazz.getName(), e);
        }
    }
}
