package com.rika.che.utils.export.valueobject;

import java.awt.Color;
import java.util.List;
import java.util.Map;

import org.apache.commons.math3.util.Pair;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.xssf.streaming.SXSSFSheet;

import com.rika.che.utils.excel.base.PoiStyleContext;
import com.rika.che.utils.export.RowProvider;
import com.rika.che.utils.export.policy.RowWritePolicy;

import lombok.Data;

@Data
public class ExportContext {

    private RowProvider rowProvider;
    private boolean boldHeader;

    public void setRowProvider(RowProvider rowProvider) {
        this.rowProvider = rowProvider;
    }

    private SXSSFSheet sheet;
    private List<DataColumn<?>> leafColumns;
    private int dimensionSize;
    private PoiStyleContext poiStyleContext;
    private CreationHelper creationHelper;
    private Map<String, CellStyle> cellStyleMap;
    private Map<Pair<String, Color>, CellStyle> cellColorStyleMap;
    private Map<String, Integer> columnMaxWidthMap;
    private RowStage activeStage;
    private RowWritePolicy activeRowWritePolicy;
    private boolean titleLeafColumn;
}
