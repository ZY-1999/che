package com.rika.che.utils.export.valueprovider;

import org.jspecify.annotations.Nullable;

public interface ValueProvider {

    @Nullable
    Object getValue(String key);

    Object getSource();
}
