package com.rika.che.utils.export.valueprovider;

import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class JavaBeanValueProvider implements ValueProvider {

    private static final Map<Class<?>, Map<String, Method>> CLASS_GETTER_CACHE = new ConcurrentHashMap<>();

    private final Object bean;
    private final Map<String, Method> getterMap;

    public JavaBeanValueProvider(Object bean) {
        this.bean = Objects.requireNonNull(bean);
        this.getterMap = CLASS_GETTER_CACHE.computeIfAbsent(bean.getClass(), JavaBeanValueProvider::resolveGetters);
    }

    @Override
    public Object getValue(String key) {
        Method getter = getterMap.get(key);
        if (getter == null) {
            return null;
        }
        try {
            return getter.invoke(bean);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getter for key: " + key, e);
        }
    }

    @Override
    public Object getSource() {
        return bean;
    }

    private static Map<String, Method> resolveGetters(Class<?> clazz) {
        try {
            BeanInfo beanInfo = Introspector.getBeanInfo(clazz);
            Map<String, Method> getters = new ConcurrentHashMap<>();
            for (PropertyDescriptor pd : beanInfo.getPropertyDescriptors()) {
                if (pd.getReadMethod() != null && !"class".equals(pd.getName())) {
                    getters.put(pd.getName(), pd.getReadMethod());
                }
            }
            return getters;
        } catch (IntrospectionException e) {
            throw new RuntimeException("Failed to introspect class: " + clazz.getName(), e);
        }
    }
}
