package com.rika.che.utils.export;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;

import com.rika.che.utils.Streams2;
import com.rika.che.utils.export.valueobject.PoiStyleContext;
import com.rika.che.utils.export.processor.cell.CellProcessorChain;
import com.rika.che.utils.export.processor.row.TitleRowHeightSetter;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportConfig;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.MergeCellMetadata;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueprovider.ValueProvider;
import com.rika.che.utils.export.valueprovider.ValueProviderFactory;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

@UtilityClass
@Slf4j
@SuppressWarnings("unchecked")
public class Export2 {

    private final int CELL_WIDTH_MAX_CHARSET_NUM = 65;
    public static final String FAKE = "FAKEFAKEFAKEFAKE";

    private static final ExportConfig DEFAULT_EXPORT_CONFIG = ExportConfig.builder().build();

    public static final ThreadLocal<ExportContext> EXPORT_CONTEXT_THREAD_LOCAL = new ThreadLocal<>();

    private SXSSFWorkbook bookWithCompressTempFiles() {
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        workbook.setCompressTempFiles(true);
        return workbook;
    }

    public <T> SXSSFWorkbook export(String sheetName, List<DataColumn<T>> columns, List<T> data) throws IOException {
        return export(sheetName, columns, data, DEFAULT_EXPORT_CONFIG);
    }

    public <T> SXSSFWorkbook export(String sheetName, List<DataColumn<T>> columns, List<T> data, ExportConfig exportConfig) throws IOException {
        Objects.requireNonNull(sheetName, "sheetName must not be null");
        Objects.requireNonNull(columns, "columns must not be null");
        Objects.requireNonNull(exportConfig, "exportConfig must not be null");
        SXSSFWorkbook workbook = bookWithCompressTempFiles();
        export0(workbook, columns, sheetName, data, exportConfig);
        return workbook;
    }

    public <T> void export(SXSSFWorkbook workbook, String sheetName, List<DataColumn<T>> columns, List<T> data) throws IOException {
        export0(workbook, columns, sheetName, data, DEFAULT_EXPORT_CONFIG);
    }

    public <T> void export(SXSSFWorkbook workbook, String sheetName, List<DataColumn<T>> columns, List<T> data, ExportConfig exportConfig) throws IOException {
        Objects.requireNonNull(workbook, "workbook must not be null");
        Objects.requireNonNull(sheetName, "sheetName must not be null");
        Objects.requireNonNull(columns, "columns must not be null");
        Objects.requireNonNull(exportConfig, "exportConfig must not be null");
        export0(workbook, columns, sheetName, data, exportConfig);
    }

    public <T> SXSSFWorkbook export(List<String> sheetNames, List<List<DataColumn<T>>> columns, List<T> data) throws IOException {
        Objects.requireNonNull(sheetNames, "sheetNames must not be null");
        Objects.requireNonNull(columns, "columns must not be null");
        if (sheetNames.size() != columns.size()) {
            throw new IllegalArgumentException("sheet数与列配置项集合数不符");
        }
        SXSSFWorkbook workbook = bookWithCompressTempFiles();
        for (int i = 0; i < sheetNames.size(); i++) {
            export0(workbook, columns.get(i), sheetNames.get(i), data, DEFAULT_EXPORT_CONFIG);
        }
        return workbook;
    }

    private <T> void export0(SXSSFWorkbook workbook, List<DataColumn<T>> dataColumns, String sheetName, List<T> data, ExportConfig exportConfig) throws IOException {
        try {
            List<DataColumn<?>> dataColumnsWildcard = (List<DataColumn<?>>) (List<?>) dataColumns;
            ExportContext exportContext = genExportContextAndCreateSheetIfNeed(workbook, sheetName, dataColumnsWildcard, exportConfig);
            EXPORT_CONTEXT_THREAD_LOCAL.set(exportContext);
            List<DataColumn<T>> leafColumns = (List<DataColumn<T>>) (List<?>) exportContext.getLeafColumns();
            SXSSFSheet sheet = exportContext.getSheet();
            List<ValueProvider> providers = ValueProviderFactory.createAll(data);
            if (!providers.isEmpty()) {
                mergeVerticalCellIfNeeded(sheet, providers, leafColumns);
                int rowCount = 0;
                int flushBatchSize = exportConfig.getEffectiveFlushBatchSize();
                for (ValueProvider provider : providers) {
                    RowWriter.write(provider, RowStage.NORMAL);
                    if (++rowCount % flushBatchSize == 0) {
                        sheet.flushRows();
                    }
                }
            }
            setColumnWidth(sheet, leafColumns);
            sheet.flushRows();
        } finally {
            EXPORT_CONTEXT_THREAD_LOCAL.remove();
        }
    }

    private ExportContext genExportContextAndCreateSheetIfNeed(SXSSFWorkbook workbook, String sheetName, List<DataColumn<?>> dataColumns, ExportConfig exportConfig) throws IOException {
        SXSSFSheet sheet = workbook.getSheet(sheetName);
        boolean needCreateHeader = sheet == null;
        if (sheet == null) {
            sheet = workbook.createSheet(sheetName);
        }
        CreationHelper creationHelper = workbook.getCreationHelper();
        List<DataColumn<?>> leafColumns = extractLeafColumns(DataColumn.of(FAKE, (List) dataColumns));
        PoiStyleContext poiStyleContext = new PoiStyleContext(workbook);
        RowProvider rowProvider = new RowProvider(sheet, leafColumns);
        ExportContext exportContext = new ExportContext(sheet, leafColumns, poiStyleContext, creationHelper, rowProvider);
        exportContext.setDimensionSize(obtainDimensionFieldSize(leafColumns));
        exportContext.setBoldHeader(exportConfig.isBoldHeader());
        EXPORT_CONTEXT_THREAD_LOCAL.set(exportContext);
        if (needCreateHeader) {
            createHeader(sheet, dataColumns);
        }
        return exportContext;
    }

    private List<DataColumn<?>> extractLeafColumns(DataColumn<?> column) {
        if (column.getChildren() == null || column.getChildren().isEmpty()) {
            return new ArrayList<>(List.of(column));
        }
        List<DataColumn<?>> leaves = new ArrayList<>();
        for (DataColumn<?> child : column.getChildren()) {
            leaves.addAll(extractLeafColumns(child));
        }
        return leaves;
    }

    private void setColumnWidth(SXSSFSheet sheet, List<? extends DataColumn<?>> dataColumns) {
        Map<String, Integer> columnMaxWidthMap = EXPORT_CONTEXT_THREAD_LOCAL.get().getColumnMaxWidthMap();
        for (int i = 0; i < dataColumns.size(); i++) {
            DataColumn<?> dataColumn = dataColumns.get(i);
            Integer charsetNum = columnMaxWidthMap.get(dataColumn.getKey());
            if (charsetNum != null) {
                sheet.setColumnWidth(i, getColumnWidth(charsetNum));
            }
        }
    }

    private void mergeVerticalCellIfNeeded(SXSSFSheet sheet, List<ValueProvider> valueList, List<? extends DataColumn<?>> leafColumns) {
        List<CellRangeAddress> firstColumnMergeCells = new ArrayList<>();
        int rowAfterHead = RowProvider.resolveCurrentRow(sheet);
        if (!leafColumns.isEmpty()) {
            DataColumn<?> firstDataColumn = leafColumns.get(0);
            if (firstDataColumn.isMergeVertically()) {
                collectMergeCellsByValue(valueList, rowAfterHead, firstDataColumn.getKey(), firstColumnMergeCells);
            } else if (firstDataColumn.getMergeGroupKeys() != null && !firstDataColumn.getMergeGroupKeys().isEmpty()) {
                collectMergeCellsByGroupKeys(valueList, rowAfterHead, firstDataColumn.getMergeGroupKeys(), firstColumnMergeCells);
            }
        }
        List<CellRangeAddress> mergeCells = new ArrayList<>();
        if (!firstColumnMergeCells.isEmpty()) {
            for (int i = 1; i < leafColumns.size(); i++) {
                DataColumn<?> dataColumn = leafColumns.get(i);
                if (dataColumn.isMergeVertically() || dataColumn.isFollowFirstColumnMerge()) {
                    for (CellRangeAddress firstColumnMergeCell : firstColumnMergeCells) {
                        mergeCells.add(new CellRangeAddress(firstColumnMergeCell.getFirstRow(), firstColumnMergeCell.getLastRow(), i, i));
                    }
                }
            }
        }
        mergeCells.addAll(firstColumnMergeCells);
        mergeCells.forEach(mergeCell -> {
            if (mergeCell.getFirstRow() != mergeCell.getLastRow()) {
                sheet.addMergedRegion(mergeCell);
            }
        });
    }

    private void collectMergeCellsByValue(List<ValueProvider> valueList, int rowAfterHead, String key, List<CellRangeAddress> result) {
        Object previousValue = valueList.get(0).getValue(key);
        int count = 0;
        for (int j = 0; j < valueList.size(); j++) {
            Object currentValue = valueList.get(j).getValue(key);
            if (Objects.equals(currentValue, previousValue)) {
                count++;
            } else {
                result.add(new CellRangeAddress(rowAfterHead + j - count, rowAfterHead + j - 1, 0, 0));
                count = 1;
            }
            previousValue = currentValue;
        }
        result.add(new CellRangeAddress(rowAfterHead + valueList.size() - count, rowAfterHead + valueList.size() - 1, 0, 0));
    }

    private void collectMergeCellsByGroupKeys(List<ValueProvider> valueList, int rowAfterHead, List<String> mergeGroupKeys, List<CellRangeAddress> result) {
        String lastSameValue = null;
        int count = 0;
        for (int j = 0; j < valueList.size(); j++) {
            ValueProvider currentProvider = valueList.get(j);
            StringBuilder sb = new StringBuilder();
            for (String mergeKey : mergeGroupKeys) {
                sb.append(currentProvider.getValue(mergeKey)).append('_');
            }
            String currentMergeKey = sb.toString();
            if (lastSameValue == null) {
                lastSameValue = currentMergeKey;
            }
            if (Objects.equals(currentMergeKey, lastSameValue)) {
                count++;
            } else {
                result.add(new CellRangeAddress(rowAfterHead + j - count, rowAfterHead + j - 1, 0, 0));
                lastSameValue = currentMergeKey;
                count = 1;
            }
        }
        result.add(new CellRangeAddress(rowAfterHead + valueList.size() - count, rowAfterHead + valueList.size() - 1, 0, 0));
    }

    private int getColumnWidth(int charsetNum) {
        return 256 * Math.min(charsetNum, CELL_WIDTH_MAX_CHARSET_NUM);
    }

    private int getColumnDepth(DataColumn<?> exportColumn) {
        if (exportColumn.getChildren() == null || exportColumn.getChildren().isEmpty()) {
            return 1;
        }
        return 1 + exportColumn.getChildren().stream().map(Export2::getColumnDepth).max(Integer::compareTo).orElse(0);
    }

    private int obtainDimensionFieldSize(List<DataColumn<?>> exportColumns) {
        List<DataColumn<?>> dimensions = Streams2.filter(exportColumns, d -> d.getDimensions() != null && !d.getDimensions().isEmpty());
        if (dimensions.isEmpty()) {
            return 0;
        }
        return dimensions.get(dimensions.size() - 1).getDimensions().size();
    }

    private void createTitleRowByMeta(List<MergeCellMetadata> metas) {
        List<Integer> titleRows = metas.stream().map(MergeCellMetadata::getStartRow).distinct().collect(Collectors.toList());
        ExportContext exportContext = EXPORT_CONTEXT_THREAD_LOCAL.get();
        RowProvider rowProvider = exportContext.getRowProvider();
        titleRows.forEach(t -> rowProvider.provideRow(RowStage.TITLE));
    }

    private void addMergeCellByMeta(List<MergeCellMetadata> metas) {
        ExportContext exportContext = EXPORT_CONTEXT_THREAD_LOCAL.get();
        for (MergeCellMetadata meta : metas) {
            CellRangeAddress mergeCell = meta.getMergeCell();
            if (mergeCell != null) {
                exportContext.getSheet().addMergedRegion(mergeCell);
            }
        }
    }

    private MetadataWrapper processHeaderCellMergeMeta(DataColumn<?> column, int depth, int currentRow, int currentCol) {
        List<MergeCellMetadata> mergeCellMetas = new ArrayList<>();
        if (column.getChildren() == null || column.getChildren().isEmpty()) {
            mergeCellMetas.add(new MergeCellMetadata(currentRow, currentRow + depth - 1, currentCol, currentCol, column, true));
            return new MetadataWrapper(mergeCellMetas, 1);
        } else {
            int span = 0;
            for (int i = 0; i < column.getChildren().size(); i++) {
                DataColumn<?> childColumn = column.getChildren().get(i);
                MetadataWrapper metadataContainer = processHeaderCellMergeMeta(childColumn, depth - 1, currentRow + 1, currentCol + span);
                span += metadataContainer.span;
                mergeCellMetas.addAll(metadataContainer.metas);
            }
            if (currentRow >= 0) {
                mergeCellMetas.add(new MergeCellMetadata(currentRow, currentRow, currentCol, currentCol + span - 1, column, false));
            }
            return new MetadataWrapper(mergeCellMetas, span);
        }
    }

    private void createHeader(SXSSFSheet sheet, List<DataColumn<?>> columns) throws IOException {
        DataColumn<?> fakeColumn = DataColumn.of(FAKE, (List) columns);
        int maxDepth = getColumnDepth(fakeColumn);
        MetadataWrapper metadataContainer = processHeaderCellMergeMeta(fakeColumn, maxDepth, -1, 0);
        List<MergeCellMetadata> mergeCellMetas = metadataContainer.metas;
        createTitleRowByMeta(mergeCellMetas);
        addMergeCellByMeta(mergeCellMetas);
        ExportContext exportContext = EXPORT_CONTEXT_THREAD_LOCAL.get();
        RowProvider rowProvider = exportContext.getRowProvider();
        for (MergeCellMetadata cellData : mergeCellMetas) {
            int columnIndex = cellData.getStartCol();
            Row row = rowProvider.accessRow(cellData.getStartRow());
            if (row == null) {
                continue;
            }
            DataColumn<?> sourceColumn = cellData.getSourceColumn();
            if (!cellData.isLeaf() && sourceColumn.isWrapText()) {
                String title = sourceColumn.getTitle();
                int lines = title.split("\n").length + 1;
                sheet.setColumnWidth(cellData.getStartCol(), getColumnWidth(sourceColumn.getTitle().length()));
                row.setHeightInPoints(lines * TitleRowHeightSetter.TITLE_STANDARD_HEIGHT);
            }

            if (sourceColumn.getHeaderHeight() != null) {
                float heightInPoints = row.getHeightInPoints();
                row.setHeightInPoints(Math.max(heightInPoints, sourceColumn.getHeaderHeight()));
            }
            exportContext.setTitleLeafColumn(cellData.isLeaf());
            Cell titleCell = row.createCell(columnIndex);
            CellProcessorChain.applyCellProcessor(titleCell, cellData.getSourceColumn(), null);
            exportContext.setTitleLeafColumn(false);
            if (sourceColumn.getHeaderNote() != null) {
                int lines = sourceColumn.getHeaderNote().split("\n").length + 2;
                Drawing<?> draw = sheet.createDrawingPatriarch();
                XSSFClientAnchor anchor = new XSSFClientAnchor(0, 0, 0, 0, cellData.getStartCol(), cellData.getStartRow(), cellData.getStartCol() + 3, cellData.getStartRow() + lines);
                Comment comment = draw.createCellComment(anchor);
                comment.setString(new XSSFRichTextString(sourceColumn.getHeaderNote()));
                Cell cell = row.getCell(columnIndex);
                cell.setCellComment(comment);
            }
        }
        sheet.flushRows();
    }

    private record MetadataWrapper(List<MergeCellMetadata> metas, int span) {}
}
