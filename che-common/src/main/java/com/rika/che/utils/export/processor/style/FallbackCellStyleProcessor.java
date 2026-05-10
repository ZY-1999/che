package com.rika.che.utils.export.processor.style;

import java.util.Set;

import org.apache.poi.ss.usermodel.CellStyle;

import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.RowStage;

public class FallbackCellStyleProcessor implements CellStyleProcessor {

    @Override
    public void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper) {
        CellStyle cellStyle = cellStyleWrapper.getCellStyle();
        if (cellStyle == null) {
            cellStyleWrapper.setCellStyle(obtainPoiStyleContext().getGeneralStyle());
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return RowStage.DATA_STAGE;
    }
}
