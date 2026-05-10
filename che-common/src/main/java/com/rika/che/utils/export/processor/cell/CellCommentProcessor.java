package com.rika.che.utils.export.processor.cell;

import java.util.Objects;
import java.util.function.BiFunction;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.jspecify.annotations.Nullable;

import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueprovider.ValueProvider;

@SuppressWarnings("unchecked")
public class CellCommentProcessor implements CellProcessor {

    @Override
    public void processCell(DataColumn<?> dataColumn, Cell cell, @Nullable ValueProvider valueProvider) {
        ExportContext exportContext = obtainExportContext();
        RowStage activeStage = exportContext.getActiveStage();
        if (dataColumn.getNoteRenderer() != null && activeStage.isNormal()) {
            BiFunction rawRenderer = dataColumn.getNoteRenderer();
            String note = (String) rawRenderer.apply(Objects.requireNonNull(valueProvider).getSource(), dataColumn);
            if (note != null && !note.isBlank()) {
                SXSSFSheet sheet = exportContext.getSheet();
                Drawing<?> draw = sheet.createDrawingPatriarch();
                XSSFClientAnchor anchor = new XSSFClientAnchor(0, 0, 0, 0, cell.getColumnIndex(), cell.getRowIndex(), cell.getColumnIndex() + 1, cell.getRowIndex() + 1);
                Comment comment = draw.createCellComment(anchor);
                comment.setString(new XSSFRichTextString(note));
                cell.setCellComment(comment);
            }
        }
    }
}
