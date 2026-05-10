package com.rika.che.utils.export.valueprovider;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.rika.che.utils.bean.BeanAccessor;

public class JavaBeanValueProvider implements ValueProvider {

    private final Object bean;
    private final Map<String, Method> getterMap;

    public JavaBeanValueProvider(Object bean) {
        this.bean = Objects.requireNonNull(bean);
        this.getterMap = BeanAccessor.accessors(bean.getClass());
    }

    @Override
    @Nullable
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
}
