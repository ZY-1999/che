package com.rika.che.utils.export.valueobject;

import org.jspecify.annotations.Nullable;

import com.rika.che.utils.export.valueprovider.ValueProvider;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CellStyleContext {
    private DataColumn<?> dataColumn;
    @Nullable
    private ValueProvider valueProvider;
}
