package com.rika.che.utils.export.processor.style;

import java.awt.Color;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

import org.apache.commons.math3.util.Pair;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;

import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.RowStage;

@SuppressWarnings({"DuplicatedCode", "unchecked"})
public class CustomBackgroundColorCellStyleProcessor implements CellStyleProcessor {

    @Override
    public void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper) {
        DataColumn<?> column = cellStyleContext.getDataColumn();
        if (column.getDynamicBackgroundColor() == null) {
            return;
        }
        Map<Pair<String, Color>, CellStyle> cellColorStyleMap = obtainExportContext().getCellColorStyleMap();
        BiFunction rawBgColor = column.getDynamicBackgroundColor();
        Color color = (Color) rawBgColor.apply(cellStyleContext.getValueProvider().getSource(), column);
        if (!cellColorStyleMap.containsKey(Pair.create(column.getKey(), color))) {
            cloneCellStyleIfNeed(cellStyleWrapper);
            XSSFCellStyle cellStyle = (XSSFCellStyle) cellStyleWrapper.getCellStyle();
            if (color != null) {
                XSSFColor xssfColor = new XSSFColor(color, new DefaultIndexedColorMap());
                cellStyle.setFillForegroundColor(xssfColor);
                cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            }
            cellColorStyleMap.put(Pair.create(column.getKey(), color), cellStyle);
        } else {
            cellStyleWrapper.setCellStyle(cellColorStyleMap.get(Pair.create(column.getKey(), color)));
            cellStyleWrapper.setCloned(true);
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return RowStage.DATA_STAGE;
    }
}
