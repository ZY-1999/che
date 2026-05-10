package com.rika.che.utils.export;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.jspecify.annotations.Nullable;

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

    public RowProvider(SXSSFSheet sheet, List<DataColumn<?>> leafColumns) {
        this.sheet = sheet;
        this.currentRow = resolveCurrentRow(sheet);
        this.rowPropertySetters = new ArrayList<>();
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
        try {
            Field innerSheetField = SXSSFSheet.class.getDeclaredField("_sh");
            innerSheetField.setAccessible(true);
            XSSFSheet sh = (XSSFSheet) innerSheetField.get(sheet);
            return sh.getPhysicalNumberOfRows() + sheet.getPhysicalNumberOfRows();
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Nullable
    public Row accessRow(int rowNum) {
        return sheet.getRow(rowNum);
    }
}
