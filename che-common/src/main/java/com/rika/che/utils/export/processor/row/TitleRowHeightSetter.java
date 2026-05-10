package com.rika.che.utils.export.processor.row;

import java.util.Set;

import org.apache.poi.ss.usermodel.Row;

import com.rika.che.utils.export.valueobject.RowStage;
import com.google.common.collect.ImmutableSet;

public class TitleRowHeightSetter implements RowPropertySetter {

    public static final float TITLE_STANDARD_HEIGHT = 20f;

    @Override
    public void process(Row row) {
        row.setHeightInPoints(TITLE_STANDARD_HEIGHT);
    }

    @Override
    public Set<RowStage> applyStage() {
        return ImmutableSet.of(RowStage.TITLE);
    }
}
