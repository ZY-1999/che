package com.rika.che.utils.export.processor.value;

import java.util.Set;
import java.util.function.BiFunction;

import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportValueContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueobject.ValueWrapper;
import com.google.common.collect.ImmutableSet;

@SuppressWarnings("unchecked")
public class ExportRenderValueExtractProcessor implements ExportValueProcessor {

    @Override
    public void doProcess(ExportValueContext context, ValueWrapper valueWrapper) {
        DataColumn<?> dataColumn = context.getDataColumn();
        if (dataColumn.getValueRenderer() != null) {
            BiFunction rawRenderer = dataColumn.getValueRenderer();
            valueWrapper.setValue(rawRenderer.apply(context.getValueProvider().getSource(), dataColumn));
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return ImmutableSet.of(RowStage.NORMAL);
    }
}
