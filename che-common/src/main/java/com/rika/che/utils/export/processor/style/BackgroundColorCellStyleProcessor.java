package com.rika.che.utils.export.processor.style;

import java.util.Set;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;

import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.RowStage;

public class BackgroundColorCellStyleProcessor implements CellStyleProcessor {

    @Override
    public void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper) {
        DataColumn<?> column = cellStyleContext.getDataColumn();
        if (column.getBackgroundColor() != null) {
            cloneCellStyleIfNeed(cellStyleWrapper);
            CellStyle cellStyle = cellStyleWrapper.getCellStyle();
            cellStyle.setFillForegroundColor(column.getBackgroundColor().getIndex());
            cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return RowStage.DATA_STAGE;
    }
}
