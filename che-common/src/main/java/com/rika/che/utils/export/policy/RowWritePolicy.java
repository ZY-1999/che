package com.rika.che.utils.export.policy;

import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.valueHolder.IValueHolder;

public interface RowWritePolicy {

    void write(ExportContext exportContext, IValueHolder valueHolder, RowStage rowStage);

    boolean support(ExportContext exportContext);
}
