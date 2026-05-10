package com.rika.che.utils.export.processor.value;

import java.util.Set;

import com.rika.che.utils.export.valueobject.ExportValueContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueobject.ValueWrapper;

public class SimpleValueExtractProcessor implements ExportValueProcessor {

    @Override
    public void doProcess(ExportValueContext context, ValueWrapper valueWrapper) {
        valueWrapper.setValue(context.getValueProvider().getValue(context.getDataColumn().getKey()));
    }

    @Override
    public Set<RowStage> applyStage() {
        return RowStage.DATA_STAGE;
    }
}
