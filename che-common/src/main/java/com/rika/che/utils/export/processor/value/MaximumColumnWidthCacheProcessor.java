package com.rika.che.utils.export.processor.value;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.ExportValueContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueobject.ValueWrapper;

import static com.rika.che.utils.export.Export2.EXPORT_CONTEXT_THREAD_LOCAL;

public class MaximumColumnWidthCacheProcessor implements ExportValueProcessor {

    private static final int STANDARD_CHARSET_NUM = 20;

    @Override
    public Set<RowStage> applyStage() {
        return Set.of(RowStage.TITLE, RowStage.NORMAL);
    }

    @Override
    public void doProcess(ExportValueContext context, ValueWrapper valueWrapper) {
        DataColumn<?> dataColumn = context.getDataColumn();
        ExportContext exportContext = EXPORT_CONTEXT_THREAD_LOCAL.get();
        if (exportContext.isTitleLeafColumn() || exportContext.getActiveStage() != RowStage.TITLE) {
            maximumColumnWidth(dataColumn.getKey(), valueWrapper.getValue(), dataColumn.getWidth());
        }
    }

    public static void maximumColumnWidth(String key, @Nullable Object value, @Nullable Integer width) {
        Integer bytes = Optional.ofNullable(value).map(Object::toString).map(String::getBytes).map(t -> t.length).orElse(0);
        Integer charsetNum = Optional.ofNullable(width)
                .orElseGet(() -> Math.max(STANDARD_CHARSET_NUM, bytes));
        ExportContext exportContext = EXPORT_CONTEXT_THREAD_LOCAL.get();
        Map<String, Integer> columnMaxCharsetMap = exportContext.getColumnMaxWidthMap();
        Integer maxCharsetNum = columnMaxCharsetMap.getOrDefault(key, 0);
        columnMaxCharsetMap.put(key, Integer.max(maxCharsetNum, charsetNum));
    }
}
