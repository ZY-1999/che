package com.rika.che.utils.export.valueobject;

import java.util.Set;

import com.google.common.collect.ImmutableSet;

public enum RowStage {
    TITLE, NORMAL;

    public boolean isNormal() {
        return this == NORMAL;
    }

    public static final Set<RowStage> DATA_STAGE = ImmutableSet.of(NORMAL);
    public static final Set<RowStage> ALL = ImmutableSet.of(TITLE, NORMAL);
}
