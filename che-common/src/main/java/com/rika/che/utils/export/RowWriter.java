package com.rika.che.utils.export;

import java.util.List;
import java.util.Objects;

import org.apache.commons.compress.utils.Lists;

import com.rika.che.utils.export.policy.DefaultRowWritePolicy;
import com.rika.che.utils.export.policy.RowWritePolicy;
import com.rika.che.utils.export.valueobject.ExportContext;
import com.rika.che.utils.export.valueobject.RowStage;
import com.rika.che.utils.export.valueprovider.ValueProvider;

import static com.rika.che.utils.export.Export2.EXPORT_CONTEXT_THREAD_LOCAL;

class RowWriter {

    private static final List<RowWritePolicy> ROW_WRITE_POLICIES = Lists.newArrayList();

    static {
        ROW_WRITE_POLICIES.add(new DefaultRowWritePolicy());
    }

    public static void write(ValueProvider valueProvider, RowStage rowStage) {
        ExportContext exportContext = EXPORT_CONTEXT_THREAD_LOCAL.get();
        RowWritePolicy activeRowWritePolicy = exportContext.getActiveRowWritePolicy();
        if (activeRowWritePolicy == null) {
            for (RowWritePolicy rowWritePolicy : ROW_WRITE_POLICIES) {
                if (rowWritePolicy.support(exportContext)) {
                    activeRowWritePolicy = rowWritePolicy;
                    exportContext.setActiveRowWritePolicy(rowWritePolicy);
                    break;
                }
            }
        }
        Objects.requireNonNull(activeRowWritePolicy);
        activeRowWritePolicy.write(exportContext, valueProvider, rowStage);
    }
}
