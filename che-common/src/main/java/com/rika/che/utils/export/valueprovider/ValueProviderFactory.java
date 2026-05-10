package com.rika.che.utils.export.valueprovider;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;

import com.rika.che.utils.valueHolder.IValueHolder;

public class ValueProviderFactory {

    public static ValueProvider create(Object source) {
        if (source instanceof IValueHolder) {
            return new ValueHolderValueProvider((IValueHolder) source);
        }
        if (source.getClass().isRecord()) {
            return new RecordValueProvider(source);
        }
        return new JavaBeanValueProvider(source);
    }

    public static List<ValueProvider> createAll(@Nullable List<?> sources) {
        if (sources == null || sources.isEmpty()) {
            return Collections.emptyList();
        }
        return sources.stream().map(ValueProviderFactory::create).collect(Collectors.toList());
    }
}
