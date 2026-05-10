package com.rika.che.utils.export.processor;

import java.util.Set;

import com.rika.che.utils.export.valueobject.RowStage;

public interface StageApplicable {

    Set<RowStage> applyStage();

    default boolean support(RowStage targetStage) {
        return applyStage().contains(targetStage);
    }
}
