package com.rika.che.utils.export.valueobject;

import com.rika.che.utils.export.valueprovider.ValueProvider;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ExportValueContext {
    private DataColumn<?> dataColumn;
    private ValueProvider valueProvider;
    private int columnIndex;
}
