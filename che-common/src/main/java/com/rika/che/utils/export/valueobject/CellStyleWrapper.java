package com.rika.che.utils.export.valueobject;

import org.apache.poi.ss.usermodel.CellStyle;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CellStyleWrapper {
    private CellStyle cellStyle;
    private boolean cloned;
}
