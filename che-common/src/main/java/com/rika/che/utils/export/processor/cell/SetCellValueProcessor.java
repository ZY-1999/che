package com.rika.che.utils.export.processor.cell;

import java.math.BigDecimal;
import java.util.function.Function;

import org.apache.poi.common.usermodel.HyperlinkType;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Hyperlink;
import org.jspecify.annotations.Nullable;

import com.rika.che.utils.export.processor.value.ExportValueProcessorChain;
import com.rika.che.utils.export.valueobject.DataColumn;
import com.rika.che.utils.export.valueprovider.ValueProvider;

@SuppressWarnings("unchecked")
public class SetCellValueProcessor implements CellProcessor {

    @Override
    public void processCell(DataColumn<?> dataColumn, Cell cell, @Nullable ValueProvider valueProvider) {
        Object value = ExportValueProcessorChain.applyExportValueProcessors(dataColumn, valueProvider, cell.getColumnIndex());
        if (value != null) {
            if (value instanceof String) {
                cell.setCellValue((String) value);
            } else if (value instanceof Integer) {
                cell.setCellValue((Integer) value);
            } else if (value instanceof Float) {
                cell.setCellValue(formatDouble(Double.valueOf((Float) value)));
            } else if (value instanceof Double) {
                cell.setCellValue((Double) value);
            } else if (value instanceof Long) {
                cell.setCellValue(Double.valueOf((Long) value));
            } else if (value instanceof BigDecimal) {
                cell.setCellValue(((BigDecimal) value).doubleValue());
            } else {
                cell.setCellValue(value.toString());
            }
        }

        if (dataColumn.getHyperlink() != null && valueProvider != null) {
            Function rawHyperlink = dataColumn.getHyperlink();
            String hyperLink = (String) rawHyperlink.apply(valueProvider.getSource());
            if (hyperLink != null) {
                CreationHelper creationHelper = obtainExportContext().getCreationHelper();
                Hyperlink hyperlink = creationHelper.createHyperlink(HyperlinkType.URL);
                hyperlink.setAddress(hyperLink);
                cell.setHyperlink(hyperlink);
            }
        }
    }

    private Double formatDouble(Double value) {
        long d1 = Math.round(value * 100);
        return (d1 * 1.0 / 100.0);
    }
}
