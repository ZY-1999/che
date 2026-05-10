package com.rika.che.utils.export.valueprovider;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.rika.che.utils.valueHolder.IValueHolder;

public class ValueHolderValueProvider implements ValueProvider {

    private final IValueHolder valueHolder;

    public ValueHolderValueProvider(IValueHolder valueHolder) {
        this.valueHolder = Objects.requireNonNull(valueHolder);
    }

    @Override
    @Nullable
    public Object getValue(String key) {
        return valueHolder.getValue(key);
    }

    @Override
    public Object getSource() {
        return valueHolder;
    }
}
