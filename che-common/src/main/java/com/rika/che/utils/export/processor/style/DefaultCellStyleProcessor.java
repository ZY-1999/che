package com.rika.che.utils.export.processor.style;

import java.util.Set;

import com.rika.che.utils.excel.base.PoiStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.RowStage;
import com.google.common.collect.ImmutableSet;

public class DefaultCellStyleProcessor implements CellStyleProcessor {

    @Override
    public void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper) {
        PoiStyleContext poiStyleContext = obtainPoiStyleContext();
        DataColumn<?> column = cellStyleContext.getDataColumn();
        if (column.getFormat() == null) {
            cellStyleWrapper.setCellStyle(poiStyleContext.getGeneralStyle());
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return ImmutableSet.of(RowStage.NORMAL);
    }
}
