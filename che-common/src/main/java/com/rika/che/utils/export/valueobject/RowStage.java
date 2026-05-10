package com.rika.che.utils.export.valueobject;

import java.util.Set;

public enum RowStage {
    TITLE, NORMAL;

    public boolean isNormal() {
        return this == NORMAL;
    }

    public static final Set<RowStage> DATA_STAGE = Set.of(NORMAL);
    public static final Set<RowStage> ALL = Set.of(TITLE, NORMAL);
}
