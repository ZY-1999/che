package com.rika.che.utils.export.valueobject;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class ExportConfig {

    private boolean boldHeader;

    @Builder.Default
    private int flushBatchSize = 0;

    public int getEffectiveFlushBatchSize() {
        return flushBatchSize < 1 ? 500 : flushBatchSize;
    }
}
