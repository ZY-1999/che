package com.rika.che.utils.export.processor.row;

import org.apache.poi.ss.usermodel.Row;

import com.rika.che.utils.export.processor.StageApplicable;

public interface RowPropertySetter extends StageApplicable {
    void process(Row row);
}
