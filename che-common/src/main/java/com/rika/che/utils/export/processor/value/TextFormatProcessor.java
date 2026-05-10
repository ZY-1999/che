package com.rika.che.utils.export.processor.value;

import java.util.Set;

import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportValueContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueobject.ValueWrapper;

public class TextFormatProcessor implements ExportValueProcessor {

    @Override
    public void doProcess(ExportValueContext context, ValueWrapper valueWrapper) {
        DataColumn<?> dataColumn = context.getDataColumn();
        if (dataColumn.getFormat() != null && dataColumn.getFormat().isText()) {
            if (valueWrapper.getValue() != null) {
                valueWrapper.setValue(valueWrapper.getValue().toString());
            }
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return RowStage.DATA_STAGE;
    }
}
