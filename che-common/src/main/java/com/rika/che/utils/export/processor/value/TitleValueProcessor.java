package com.rika.che.utils.export.processor.value;

import java.util.Set;

import com.rika.che.utils.export.valueobject.ExportValueContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueobject.ValueWrapper;
import com.google.common.collect.ImmutableSet;

public class TitleValueProcessor implements ExportValueProcessor {

    @Override
    public Set<RowStage> applyStage() {
        return ImmutableSet.of(RowStage.TITLE);
    }

    @Override
    public void doProcess(ExportValueContext context, ValueWrapper valueWrapper) {
        valueWrapper.setValue(context.getDataColumn().getTitle());
    }
}
