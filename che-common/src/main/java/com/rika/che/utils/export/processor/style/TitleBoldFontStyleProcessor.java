package com.rika.che.utils.export.processor.style;

import java.util.Set;

import org.apache.commons.lang3.BooleanUtils;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;

import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.google.common.collect.ImmutableSet;

public class TitleBoldFontStyleProcessor implements CellStyleProcessor {

    @Override
    public void process(CellStyleContext cellStyleContext, CellStyleWrapper cellStyleWrapper) {
        ExportContext exportContext = obtainExportContext();
        DataColumn<?> dataColumn = cellStyleContext.getDataColumn();
        if (exportContext.isBoldHeader() || BooleanUtils.isTrue(dataColumn.getBoldHeader())) {
            cloneCellStyleIfNeed(cellStyleWrapper);
            XSSFCellStyle cellStyle = (XSSFCellStyle) cellStyleWrapper.getCellStyle();
            XSSFFont font = cellStyle.getFont();
            font.setBold(true);
            if (BooleanUtils.isFalse(dataColumn.getBoldHeader())) {
                font.setBold(false);
            }
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return ImmutableSet.of(RowStage.TITLE);
    }
}
