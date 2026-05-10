package com.rika.che.utils.export.valueobject;

import org.apache.poi.ss.util.CellRangeAddress;
import org.jspecify.annotations.Nullable;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MergeCellMetadata {
    private int startRow;
    private int endRow;
    private int startCol;
    private int endCol;
    private DataColumn<?> sourceColumn;
    private boolean leaf;

    @Nullable
    public CellRangeAddress getMergeCell() {
        if (startRow != endRow || startCol != endCol) {
            return new CellRangeAddress(startRow, endRow, startCol, endCol);
        }
        return null;
    }
}
