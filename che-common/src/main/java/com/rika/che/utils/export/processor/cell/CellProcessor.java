package com.rika.che.utils.export.processor.cell;

import org.apache.poi.ss.usermodel.Cell;
import org.jspecify.annotations.Nullable;

import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueprovider.ValueProvider;

import static com.rika.che.utils.export.Export2.EXPORT_CONTEXT_THREAD_LOCAL;

public interface CellProcessor {

    void processCell(DataColumn<?> dataColumn, Cell cell, @Nullable ValueProvider valueProvider);

    default ExportContext obtainExportContext() {
        return EXPORT_CONTEXT_THREAD_LOCAL.get();
    }
}
