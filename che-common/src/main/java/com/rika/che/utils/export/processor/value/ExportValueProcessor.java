package com.rika.che.utils.export.processor.value;

import com.rika.che.utils.export.processor.StageApplicable;
import com.rika.che.utils.export.valueobject.ExportValueContext;
import com.rika.che.utils.export.valueobject.ValueWrapper;

public interface ExportValueProcessor extends StageApplicable {

    void doProcess(ExportValueContext context, ValueWrapper valueWrapper);
}
