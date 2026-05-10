package com.rika.che.utils.export.processor.row;

import java.util.Set;

import org.apache.poi.ss.usermodel.Row;

import com.rika.che.utils.export.valueobject.RowStage;
import com.google.common.collect.ImmutableSet;

public class NormalRowHeightSetter implements RowPropertySetter {

    private static final float STANDARD_HEIGHT = 15f;
    private final boolean shouldSetStandardHeight;

    public NormalRowHeightSetter(boolean shouldSetStandardHeight) {
        this.shouldSetStandardHeight = shouldSetStandardHeight;
    }

    @Override
    public void process(Row row) {
        if (shouldSetStandardHeight) {
            row.setHeightInPoints(STANDARD_HEIGHT);
        }
    }

    @Override
    public Set<RowStage> applyStage() {
        return ImmutableSet.of(RowStage.NORMAL);
    }
}
