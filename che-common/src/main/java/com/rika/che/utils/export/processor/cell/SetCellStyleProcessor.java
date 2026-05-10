package com.rika.che.utils.export.processor.cell;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;

import com.rika.che.utils.export.processor.style.CellStyleProcessorChain;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.valueHolder.IValueHolder;

public class SetCellStyleProcessor implements CellProcessor {

    @Override
    public void processCell(DataColumn dataColumn, Cell cell, IValueHolder valueHolder) {
        CellStyle cellStyle = CellStyleProcessorChain.applyCellStyleProcessors(dataColumn, valueHolder);
        cell.setCellStyle(cellStyle);
    }
}
