package com.rika.che.utils.export.processor.style;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;

import com.rika.che.utils.export.valueobject.PoiStyleContext;
import com.rika.che.utils.export.processor.StageApplicable;
import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.ExportContext;

import static com.rika.che.utils.export.Export2.EXPORT_CONTEXT_THREAD_LOCAL;

public interface CellStyleProcessor extends StageApplicable {

    void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper);

    default PoiStyleContext obtainPoiStyleContext() {
        return obtainExportContext().getPoiStyleContext();
    }

    default ExportContext obtainExportContext() {
        return EXPORT_CONTEXT_THREAD_LOCAL.get();
    }

    default void cloneCellStyleIfNeed(CellStyleWrapper cellStyleWrapper) {
        if (!cellStyleWrapper.isCloned()) {
            ExportContext exportContext = obtainExportContext();
            PoiStyleContext poiStyleContext = exportContext.getPoiStyleContext();
            CellStyle clonedCellStyle = poiStyleContext.copyStyleFrom(cellStyleWrapper.getCellStyle());
            XSSFCellStyle cellStyle = (XSSFCellStyle) cellStyleWrapper.getCellStyle();
            Font font = poiStyleContext.copyFont(cellStyle.getFont());
            clonedCellStyle.setFont(font);
            cellStyleWrapper.setCellStyle(clonedCellStyle);
            cellStyleWrapper.setCloned(true);
        }
    }
}
