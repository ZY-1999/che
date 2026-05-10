package com.rika.che.utils.export.processor.style;

import java.util.Set;

import org.apache.poi.ss.usermodel.CellStyle;

import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.RowStage;

public class BreakLineCellStyleProcessor implements CellStyleProcessor {

    @Override
    public void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper) {
        DataColumn<?> column = cellStyleContext.getDataColumn();
        if (column.isWrapText()) {
            cloneCellStyleIfNeed(cellStyleWrapper);
            CellStyle cellStyle = cellStyleWrapper.getCellStyle();
            cellStyle.setWrapText(true);
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return RowStage.ALL;
    }
}
