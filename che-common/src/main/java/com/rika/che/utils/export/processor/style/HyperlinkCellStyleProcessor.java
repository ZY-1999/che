package com.rika.che.utils.export.processor.style;

import java.util.Set;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;

public class HyperlinkCellStyleProcessor implements CellStyleProcessor {

    @Override
    public void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper) {
        ExportContext exportContext = obtainExportContext();
        SXSSFWorkbook wb = exportContext.getSheet().getWorkbook();
        DataColumn<?> column = cellStyleContext.getDataColumn();
        if (column.getHyperlink() != null) {
            cloneCellStyleIfNeed(cellStyleWrapper);
            CellStyle cellStyle = cellStyleWrapper.getCellStyle();
            Font font = wb.createFont();
            font.setUnderline(Font.U_SINGLE);
            font.setColor(IndexedColors.BLUE.getIndex());
            cellStyle.setFont(font);
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return RowStage.DATA_STAGE;
    }
}
