package com.rika.che.utils.export.processor.style;

import java.util.Set;

import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;

import com.rika.che.utils.excel.base.PoiStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.RowStage;
import com.google.common.collect.ImmutableSet;

import static com.rika.che.utils.excel.base.PoiStyleContext.STANDARD_FONT_SIZE;

public class TitleCellStyleProcessor implements CellStyleProcessor {

    @Override
    public void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper) {
        DataColumn<?> column = cellStyleContext.getDataColumn();
        PoiStyleContext poiStyleContext = obtainPoiStyleContext();
        cellStyleWrapper.setCellStyle(poiStyleContext.getCenterTitleStyle());
        if (column.getHeaderBackgroundColor() != null) {
            cloneCellStyleIfNeed(cellStyleWrapper);
            XSSFCellStyle cellStyle = (XSSFCellStyle) cellStyleWrapper.getCellStyle();
            XSSFColor xssfColor = new XSSFColor(column.getHeaderBackgroundColor(), new DefaultIndexedColorMap());
            cellStyle.setFillForegroundColor(xssfColor);
            cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }

        if (column.getHeaderFontColor() != null) {
            SXSSFWorkbook wb = poiStyleContext.getWb();
            cloneCellStyleIfNeed(cellStyleWrapper);
            XSSFCellStyle cellStyle = (XSSFCellStyle) cellStyleWrapper.getCellStyle();
            Font colorFont = wb.createFont();
            colorFont.setFontHeightInPoints(STANDARD_FONT_SIZE);
            colorFont.setFontName("Arial");
            colorFont.setColor(column.getHeaderFontColor().getIndex());
            cellStyle.setFont(colorFont);
        }

        if (column.getHeaderAlignment() != null) {
            cloneCellStyleIfNeed(cellStyleWrapper);
            XSSFCellStyle cellStyle = (XSSFCellStyle) cellStyleWrapper.getCellStyle();
            cellStyle.setAlignment(column.getHeaderAlignment());
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return ImmutableSet.of(RowStage.TITLE);
    }
}
