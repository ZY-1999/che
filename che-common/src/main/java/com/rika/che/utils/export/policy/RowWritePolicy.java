package com.rika.che.utils.export.policy;

import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueprovider.ValueProvider;

public interface RowWritePolicy {

    void write(ExportContext exportContext, ValueProvider valueProvider, RowStage rowStage);

    boolean support(ExportContext exportContext);
}
