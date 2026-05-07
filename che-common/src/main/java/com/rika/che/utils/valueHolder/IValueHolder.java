package com.rika.che.utils.valueHolder;

import java.util.List;
import java.util.Map;

public interface IValueHolder {

    Object getValue(String field);

    List<String> getFields();

    boolean containsField(String field);

    void setValue(String field, Object value);

    Map<String, Object> values();

    <T> T getValueAs(String field);
}
