package com.rika.che.utils.export.processor.cell;

import java.util.List;

import org.apache.commons.compress.utils.Lists;
import org.apache.poi.ss.usermodel.Cell;

import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueprovider.ValueProvider;

public class CellProcessorChain {

    private static final List<CellProcessor> CELL_PROCESSORS = Lists.newArrayList();

    static {
        CELL_PROCESSORS.add(new SetCellValueProcessor());
        CELL_PROCESSORS.add(new SetCellStyleProcessor());
        CELL_PROCESSORS.add(new CellCommentProcessor());
    }

    public static void applyCellProcessor(Cell cell, DataColumn<?> dataColumn, ValueProvider valueProvider) {
        for (CellProcessor cellProcessor : CELL_PROCESSORS) {
            cellProcessor.processCell(dataColumn, cell, valueProvider);
        }
    }
}
