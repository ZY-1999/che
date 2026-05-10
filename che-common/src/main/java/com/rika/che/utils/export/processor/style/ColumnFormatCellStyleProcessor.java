package com.rika.che.utils.export.processor.style;

import java.util.Set;

import com.rika.che.utils.export.valueobject.PoiStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.RowStage;

public class ColumnFormatCellStyleProcessor implements CellStyleProcessor {

    @Override
    public void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper) {
        PoiStyleContext poiStyleContext = obtainPoiStyleContext();
        DataColumn<?> column = cellStyleContext.getDataColumn();
        if (column.getFormat() != null) {
            switch (column.getFormat()) {
                case PRICE:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getPriceStyle());
                    return;
                case DECIMAL:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getDecimalStyle());
                    return;
                case DECIMAL3:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getDecimal3Style());
                    return;
                case DECIMAL4:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getDecimal4Style());
                    return;
                case DECIMAL5:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getDecimal5Style());
                    return;
                case DECIMAL16:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getDecimal16Style());
                    return;
                case INTEGER_PERCENT:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getIntegerPercentStyle());
                    return;
                case PERCENT:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getPercentStyle());
                    return;
                case PERCENT_WITH_SIGN:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getPercentWithSignStyle());
                    return;
                case PERCENT3:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getPercent3Style());
                    return;
                case PERCENT4:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getPercent4Style());
                    return;
                case TEXT_PERCENT:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getTextPercentStyle());
                    return;
                default:
                    cellStyleWrapper.setCellStyle(poiStyleContext.getGeneralStyle());
            }
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return RowStage.DATA_STAGE;
    }
}
