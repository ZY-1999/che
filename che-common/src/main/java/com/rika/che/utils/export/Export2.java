package com.rika.che.utils.export;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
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
import com.rika.che.utils.excel.base.PoiStyleContext;
import com.rika.che.utils.export.processor.cell.CellProcessorChain;
import com.rika.che.utils.export.processor.row.TitleRowHeightSetter;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportConfig;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.MergeCellMetadata;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueprovider.ValueProvider;
import com.rika.che.utils.export.valueprovider.ValueProviderFactory;
import com.rika.che.utils.valueHolder.IValueHolder;
import com.google.common.base.Preconditions;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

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
        SXSSFWorkbook workbook = bookWithCompressTempFiles();
        export0(workbook, columns, sheetName, data, exportConfig);
        return workbook;
    }

    public <T> void export(SXSSFWorkbook workbook, String sheetName, List<DataColumn<T>> columns, List<T> data) throws IOException {
        export0(workbook, columns, sheetName, data, DEFAULT_EXPORT_CONFIG);
    }

    public <T> void export(SXSSFWorkbook workbook, String sheetName, List<DataColumn<T>> columns, List<T> data, ExportConfig exportConfig) throws IOException {
        export0(workbook, columns, sheetName, data, exportConfig);
    }

    public <T> SXSSFWorkbook export(List<String> sheetNames, List<List<DataColumn<T>>> columns, List<T> data) throws IOException {
        SXSSFWorkbook workbook = bookWithCompressTempFiles();
        Preconditions.checkArgument(sheetNames.size() == columns.size(), "sheet数与列配置项集合数不符");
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
            if (CollectionUtils.isNotEmpty(providers)) {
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
        ExportContext exportContext = new ExportContext();
        exportContext.setDimensionSize(obtainDimensionFieldSize(leafColumns));
        exportContext.setSheet(sheet);
        exportContext.setPoiStyleContext(new PoiStyleContext(workbook));
        exportContext.setCreationHelper(creationHelper);
        exportContext.setCellStyleMap(Maps.newHashMap());
        exportContext.setCellColorStyleMap(Maps.newHashMap());
        exportContext.setColumnMaxWidthMap(Maps.newHashMap());
        exportContext.setLeafColumns(leafColumns);
        exportContext.setBoldHeader(exportConfig.isBoldHeader());
        EXPORT_CONTEXT_THREAD_LOCAL.set(exportContext);
        exportContext.setRowProvider(new RowProvider());
        if (needCreateHeader) {
            createHeader(sheet, dataColumns);
        }
        return exportContext;
    }

    private List<DataColumn<?>> extractLeafColumns(DataColumn<?> column) {
        if (CollectionUtils.isEmpty(column.getChildren())) {
            return Lists.newArrayList(column);
        }
        List<DataColumn<?>> leaves = Lists.newArrayList();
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
        List<CellRangeAddress> firstColumnMergeCells = Lists.newArrayList();
        int rowAfterHead = RowProvider.resolveCurrentRow(sheet);
        if (CollectionUtils.isNotEmpty(leafColumns)) {
            DataColumn<?> firstDataColumn = Iterables.getFirst(leafColumns, null);
            if (Objects.requireNonNull(firstDataColumn).isMergeVertically()) {
                Object previousValue = valueList.get(0).getValue(firstDataColumn.getKey());
                int count = 0;
                for (int j = 0; j < valueList.size(); j++) {
                    Object currentValue = valueList.get(j).getValue(firstDataColumn.getKey());
                    if (Objects.equals(currentValue, previousValue)) {
                        count++;
                    } else {
                        firstColumnMergeCells.add(new CellRangeAddress(rowAfterHead + j - count, rowAfterHead + j - 1, 0, 0));
                        count = 1;
                    }
                    previousValue = currentValue;
                }
                firstColumnMergeCells.add(new CellRangeAddress(rowAfterHead + valueList.size() - count, rowAfterHead + valueList.size() - 1, 0, 0));
            } else if (CollectionUtils.isNotEmpty(firstDataColumn.getMergeGroupKeys())) {
                String lastSameVale = null;
                int count = 0;
                for (int j = 0; j < valueList.size(); j++) {
                    String previousValue = "";
                    ValueProvider previousValueProvider = valueList.get(j);
                    for (String mergeKey : firstDataColumn.getMergeGroupKeys()) {
                    Object mergeValue = previousValueProvider.getValue(mergeKey);
                    previousValue += mergeValue + "_";
                    }
                    if (lastSameVale == null) {
                        lastSameVale = previousValue;
                    }
                    if (Objects.equals(previousValue, lastSameVale)) {
                        count++;
                    } else {
                        firstColumnMergeCells.add(new CellRangeAddress(rowAfterHead + j - count, rowAfterHead + j - 1, 0, 0));
                        lastSameVale = previousValue;
                        count = 1;
                    }
                }
                firstColumnMergeCells.add(new CellRangeAddress(rowAfterHead + valueList.size() - count, rowAfterHead + valueList.size() - 1, 0, 0));
            }
        }
        List<CellRangeAddress> mergeCells = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(firstColumnMergeCells)) {
            for (int i = 1; i < leafColumns.size(); i++) {
                DataColumn<?> dataColumn = leafColumns.get(i);
                if (dataColumn.isMergeVertically()) {
                    for (CellRangeAddress firstColumnMergeCell : firstColumnMergeCells) {
                        mergeCells.add(new CellRangeAddress(firstColumnMergeCell.getFirstRow(), firstColumnMergeCell.getLastRow(), i, i));
                    }
                } else if (dataColumn.isFollowFirstColumnMerge()) {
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

    private int getColumnWidth(int charsetNum) {
        return 256 * Math.min(charsetNum, CELL_WIDTH_MAX_CHARSET_NUM);
    }

    private int getColumnDepth(DataColumn<?> exportColumn) {
        if (CollectionUtils.isEmpty(exportColumn.getChildren())) {
            return 1;
        }
        return 1 + exportColumn.getChildren().stream().map(Export2::getColumnDepth).max(Integer::compareTo).orElse(0);
    }

    private int obtainDimensionFieldSize(List<DataColumn<?>> exportColumns) {
        List<DataColumn<?>> dimensions = Streams2.filter(exportColumns, d -> CollectionUtils.isNotEmpty(d.getDimensions()));
        if (CollectionUtils.isEmpty(dimensions)) {
            return 0;
        }
        return Iterables.getLast(dimensions).getDimensions().size();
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
        List<MergeCellMetadata> mergeCellMetas = Lists.newArrayList();
        if (CollectionUtils.isEmpty(column.getChildren())) {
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

    private class MetadataWrapper {
        private final List<MergeCellMetadata> metas;
        private final int span;

        public MetadataWrapper(List<MergeCellMetadata> metas, int span) {
            this.metas = metas;
            this.span = span;
        }
    }
}
