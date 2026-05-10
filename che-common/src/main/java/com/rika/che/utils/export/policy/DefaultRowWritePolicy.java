package com.rika.che.utils.export.policy;

import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;

import com.rika.che.utils.export.RowProvider;
import com.rika.che.utils.export.processor.cell.CellProcessorChain;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueprovider.ValueProvider;

public class DefaultRowWritePolicy implements RowWritePolicy {

    @Override
    public void write(ExportContext exportContext, ValueProvider valueProvider, RowStage rowStage) {
        RowProvider rowProvider = exportContext.getRowProvider();
        List<DataColumn<?>> leafColumns = exportContext.getLeafColumns();
        Row currentRow = rowProvider.provideRow(rowStage);
        for (int j = 0; j < leafColumns.size(); j++) {
            DataColumn<?> leafColumn = leafColumns.get(j);
            Cell cell = currentRow.createCell(j);
            CellProcessorChain.applyCellProcessor(cell, leafColumn, valueProvider);
        }
    }

    @Override
    public boolean support(ExportContext exportContext) {
        return true;
    }
}
