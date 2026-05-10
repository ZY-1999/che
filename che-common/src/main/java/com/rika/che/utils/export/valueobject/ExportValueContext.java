package com.rika.che.utils.export.valueobject;

import com.rika.che.utils.valueHolder.IValueHolder;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ExportValueContext {
    private DataColumn dataColumn;
    private IValueHolder valueHolder;
    private int columnIndex;
}
