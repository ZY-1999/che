package com.rika.che.utils.export.processor.value;

import java.util.Set;

import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportValueContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueobject.ValueWrapper;
import com.rika.che.utils.valueHolder.IValueHolder;

public class SimpleValueExtractProcessor implements ExportValueProcessor {

    @Override
    public void doProcess(ExportValueContext context, ValueWrapper valueWrapper) {
        IValueHolder valueHolder = context.getValueHolder();
        DataColumn dataColumn = context.getDataColumn();
        valueWrapper.setValue(valueHolder.getValue(dataColumn.getKey()));
    }

    @Override
    public Set<RowStage> applyStage() {
        return RowStage.DATA_STAGE;
    }
}
