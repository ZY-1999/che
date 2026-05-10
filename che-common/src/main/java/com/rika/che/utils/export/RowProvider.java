package com.rika.che.utils.export;

import java.lang.reflect.Field;
import java.util.List;

import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFSheet;

import com.rika.che.utils.export.processor.row.NormalRowHeightSetter;
import com.rika.che.utils.export.processor.row.RowPropertySetter;
import com.rika.che.utils.export.processor.row.TitleRowHeightSetter;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;

import static com.rika.che.utils.export.Export2.EXPORT_CONTEXT_THREAD_LOCAL;

public class RowProvider {

    private final SXSSFSheet sheet;
    private int currentRow;
    private final List<RowPropertySetter> rowPropertySetters;

    public RowProvider() {
        ExportContext exportContext = EXPORT_CONTEXT_THREAD_LOCAL.get();
        this.sheet = exportContext.getSheet();
        this.currentRow = RowProvider.resolveCurrentRow(sheet);
        this.rowPropertySetters = Lists.newArrayList();
        List<DataColumn<?>> leafColumns = exportContext.getLeafColumns();
        boolean shouldSetStandardHeight = leafColumns.stream().noneMatch(DataColumn::isWrapText);
        rowPropertySetters.add(new NormalRowHeightSetter(shouldSetStandardHeight));
        rowPropertySetters.add(new TitleRowHeightSetter());
    }

    public Row provideRow(RowStage rowStage) {
        ExportContext exportContext = EXPORT_CONTEXT_THREAD_LOCAL.get();
        SXSSFSheet sheet = exportContext.getSheet();
        exportContext.setActiveStage(rowStage);
        Row row = sheet.createRow(currentRow++);
        for (RowPropertySetter rowPropertySetter : rowPropertySetters) {
            if (rowPropertySetter.support(rowStage)) {
                rowPropertySetter.process(row);
            }
        }
        return row;
    }

    public static int resolveCurrentRow(SXSSFSheet sheet) {
        Field innerSheetField = FieldUtils.getDeclaredField(SXSSFSheet.class, "_sh", true);
        try {
            XSSFSheet sh = (XSSFSheet) innerSheetField.get(sheet);
            return sh.getPhysicalNumberOfRows() + sheet.getPhysicalNumberOfRows();
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public Row accessRow(int rowNum) {
        return sheet.getRow(rowNum);
    }
}
