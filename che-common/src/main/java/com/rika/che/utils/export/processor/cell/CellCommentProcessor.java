package com.rika.che.utils.export.processor.cell;

import java.util.function.BiFunction;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;

import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueprovider.ValueProvider;

@SuppressWarnings("unchecked")
public class CellCommentProcessor implements CellProcessor {

    @Override
    public void processCell(DataColumn<?> dataColumn, Cell cell, ValueProvider valueProvider) {
        ExportContext exportContext = obtainExportContext();
        RowStage activeStage = exportContext.getActiveStage();
        if (dataColumn.getNoteRenderer() != null && activeStage.isNormal()) {
            BiFunction rawRenderer = dataColumn.getNoteRenderer();
            String note = (String) rawRenderer.apply(valueProvider.getSource(), dataColumn);
            if (StringUtils.isNotBlank(note)) {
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
