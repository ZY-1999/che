package com.rika.che.utils.export.processor.style;

import java.util.Set;

import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;

import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;

public class TitleBoldFontStyleProcessor implements CellStyleProcessor {

    @Override
    public void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper) {
        ExportContext exportContext = obtainExportContext();
        DataColumn<?> dataColumn = cellStyleContext.getDataColumn();
        if (exportContext.isBoldHeader() || Boolean.TRUE.equals(dataColumn.getBoldHeader())) {
            cloneCellStyleIfNeed(cellStyleWrapper);
            XSSFCellStyle cellStyle = (XSSFCellStyle) cellStyleWrapper.getCellStyle();
            XSSFFont font = cellStyle.getFont();
            font.setBold(true);
            if (Boolean.FALSE.equals(dataColumn.getBoldHeader())) {
                font.setBold(false);
            }
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return Set.of(RowStage.TITLE);
    }
}
