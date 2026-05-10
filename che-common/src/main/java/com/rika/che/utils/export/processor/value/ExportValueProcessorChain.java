package com.rika.che.utils.export.processor.value;

import java.util.List;

import org.apache.commons.compress.utils.Lists;

import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.ExportValueContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueobject.ValueWrapper;
import com.rika.che.utils.export.valueprovider.ValueProvider;

import static com.rika.che.utils.export.Export2.EXPORT_CONTEXT_THREAD_LOCAL;

public class ExportValueProcessorChain {

    private static final List<ExportValueProcessor> EXPORT_VALUE_PROCESSORS = Lists.newArrayList();

    static {
        EXPORT_VALUE_PROCESSORS.add(new TitleValueProcessor());
        EXPORT_VALUE_PROCESSORS.add(new SimpleValueExtractProcessor());
        EXPORT_VALUE_PROCESSORS.add(new ExportRenderValueExtractProcessor());
        EXPORT_VALUE_PROCESSORS.add(new TextFormatProcessor());
        EXPORT_VALUE_PROCESSORS.add(new MaximumColumnWidthCacheProcessor());
    }

    public static Object applyExportValueProcessors(DataColumn<?> dataColumn, ValueProvider valueProvider, int columnIndex) {
        ExportContext exportContext = EXPORT_CONTEXT_THREAD_LOCAL.get();
        RowStage activeStage = exportContext.getActiveStage();
        ExportValueContext exportValueContext = new ExportValueContext(dataColumn, valueProvider, columnIndex);
        ValueWrapper valueWrapper = new ValueWrapper(null);

        for (ExportValueProcessor exportValueProcessor : EXPORT_VALUE_PROCESSORS) {
            if (exportValueProcessor.support(activeStage)) {
                exportValueProcessor.doProcess(exportValueContext, valueWrapper);
            }
        }
        return valueWrapper.getValue();
    }
}
