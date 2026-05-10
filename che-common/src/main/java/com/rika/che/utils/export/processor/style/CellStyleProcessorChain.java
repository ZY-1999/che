package com.rika.che.utils.export.processor.style;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.poi.ss.usermodel.CellStyle;
import org.jspecify.annotations.Nullable;

import com.rika.che.utils.export.valueobject.CellStyleContext;
import com.rika.che.utils.export.valueobject.CellStyleWrapper;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.PoiStyleContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueprovider.ValueProvider;

import static com.rika.che.utils.export.Export2.EXPORT_CONTEXT_THREAD_LOCAL;

public class CellStyleProcessorChain {

    private static final List<CellStyleProcessor> CELL_STYLE_PROCESSORS = new ArrayList<>();
    static {
        CELL_STYLE_PROCESSORS.add(new TitleCellStyleProcessor());
        CELL_STYLE_PROCESSORS.add(new TitleBoldFontStyleProcessor());
        CELL_STYLE_PROCESSORS.add(new ColumnFormatCellStyleProcessor());
        CELL_STYLE_PROCESSORS.add(new CustomBackgroundColorCellStyleProcessor());
        CELL_STYLE_PROCESSORS.add(new BackgroundColorCellStyleProcessor());
        CELL_STYLE_PROCESSORS.add(new AlignCellStyleProcessor());
        CELL_STYLE_PROCESSORS.add(new BreakLineCellStyleProcessor());
        CELL_STYLE_PROCESSORS.add(new HyperlinkCellStyleProcessor());
        CELL_STYLE_PROCESSORS.add(new FallbackCellStyleProcessor());
        CELL_STYLE_PROCESSORS.add(new CacheColumnCellStyleProcessor());
    }

    public static CellStyle applyCellStyleProcessors(DataColumn<?> dataColumn, @Nullable ValueProvider valueProvider) {
        ExportContext exportContext = EXPORT_CONTEXT_THREAD_LOCAL.get();
        Map<String, CellStyle> cellStyleCacheMap = exportContext.getCellStyleMap();
        RowStage activeStage = exportContext.getActiveStage();
        if (activeStage.isNormal() && cellStyleCacheMap.containsKey(dataColumn.getKey())) {
            return cellStyleCacheMap.get(dataColumn.getKey());
        }

        CellStyleContext cellStyleContext = new CellStyleContext(dataColumn, valueProvider);
        CellStyle defaultCellStyle = CELL_STYLE_PROCESSORS.get(0).obtainPoiStyleContext().getGeneralStyle();
        CellStyleWrapper cellStyleWrapper = new CellStyleWrapper(defaultCellStyle, false);
        for (CellStyleProcessor cellStyleProcessor : CELL_STYLE_PROCESSORS) {
            if (cellStyleProcessor.support(activeStage)) {
                cellStyleProcessor.process(cellStyleContext, cellStyleWrapper);
            }
        }
        return Objects.requireNonNull(cellStyleWrapper.getCellStyle());
    }
}
