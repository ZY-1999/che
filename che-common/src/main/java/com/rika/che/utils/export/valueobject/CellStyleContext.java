package com.rika.che.utils.export.valueobject;

import com.rika.che.utils.valueHolder.IValueHolder;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CellStyleContext {
    private DataColumn dataColumn;
    private IValueHolder valueHolder;
}
