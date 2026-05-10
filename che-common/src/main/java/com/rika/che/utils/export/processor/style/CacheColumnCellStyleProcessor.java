package com.rika.che.utils.export.processor.style;

import java.util.Map;
import java.util.Set;

import org.apache.poi.ss.usermodel.CellStyle;

import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;

public class CacheColumnCellStyleProcessor implements CellStyleProcessor {

    @Override
    public void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper) {
        ExportContext exportContext = obtainExportContext();
        DataColumn<?> column = cellStyleContext.getDataColumn();
        CellStyle cellStyle = cellStyleWrapper.getCellStyle();
        if (column.getDynamicBackgroundColor() == null && exportContext.getActiveStage().isNormal()) {
            Map<String, CellStyle> cellStyleMap = exportContext.getCellStyleMap();
            cellStyleMap.putIfAbsent(column.getKey(), cellStyle);
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return RowStage.DATA_STAGE;
    }
}
