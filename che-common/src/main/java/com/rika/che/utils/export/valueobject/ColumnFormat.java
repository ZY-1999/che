package com.rika.che.utils.export.valueobject;

public enum ColumnFormat {
    TEXT,
    PRICE,
    PERCENT,
    PERCENT3,
    PERCENT_WITH_SIGN,
    INTEGER_PERCENT,
    PERCENT4,
    TEXT_PERCENT,
    INTEGER,
    DECIMAL,
    DECIMAL3,
    DECIMAL4,
    DECIMAL5,
    DECIMAL16,
    DURATION,
    DAY_HOUR_MINUTE,
    DAY,
    HOUR,
    MINUTE,
    SECOND,
    LOCAL_TIME,
    ATTENDANCE_LOCAL_TIME;

    public boolean isPercent() {
        return this == PERCENT || this == PERCENT3 || this == PERCENT4 || this == INTEGER_PERCENT || this == PERCENT_WITH_SIGN;
    }

    public boolean isDecimal() {
        return this == DECIMAL || this == DECIMAL3 || this == DECIMAL5 || this == DECIMAL4 || this == DECIMAL16 || this == INTEGER;
    }

    public boolean isPrice() {
        return this == PRICE;
    }

    public boolean isTimeFormat() {
        return this == DURATION || this == HOUR || this == MINUTE || this == DAY || this == LOCAL_TIME || this == DAY_HOUR_MINUTE
                || this == ATTENDANCE_LOCAL_TIME;
    }

    public boolean isText() {
        return this == TEXT;
    }
}
