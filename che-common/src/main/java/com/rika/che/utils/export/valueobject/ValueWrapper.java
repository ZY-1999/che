package com.rika.che.utils.export.valueobject;

import org.jspecify.annotations.Nullable;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ValueWrapper {
    @Nullable
    private Object value;
}
