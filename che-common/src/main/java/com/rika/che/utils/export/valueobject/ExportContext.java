package com.rika.che.utils.export.valueobject;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.jspecify.annotations.Nullable;

import com.rika.che.utils.export.RowProvider;
import com.rika.che.utils.export.policy.RowWritePolicy;

import lombok.Getter;
import lombok.Setter;

@Getter
public class ExportContext {

    private final SXSSFSheet sheet;
    private final List<DataColumn<?>> leafColumns;
    @Setter
    private int dimensionSize;
    private final PoiStyleContext poiStyleContext;
    private final CreationHelper creationHelper;
    private final Map<String, CellStyle> cellStyleMap;
    private final Map<Map.Entry<String, Color>, CellStyle> cellColorStyleMap;
    private final Map<String, Integer> columnMaxWidthMap;
    @Setter
    private boolean boldHeader;
    private final RowProvider rowProvider;

    @Setter
    private RowStage activeStage = RowStage.NORMAL;
    @Setter
    @Nullable
    private RowWritePolicy activeRowWritePolicy;
    @Setter
    private boolean titleLeafColumn;

    public ExportContext(SXSSFSheet sheet, List<DataColumn<?>> leafColumns,
                         PoiStyleContext poiStyleContext, CreationHelper creationHelper,
                         RowProvider rowProvider) {
        this.sheet = sheet;
        this.leafColumns = leafColumns;
        this.poiStyleContext = poiStyleContext;
        this.creationHelper = creationHelper;
        this.cellStyleMap = new HashMap<>();
        this.cellColorStyleMap = new HashMap<>();
        this.columnMaxWidthMap = new HashMap<>();
        this.rowProvider = rowProvider;
    }
}
