package com.rika.che.utils.jackson.serializer;

import java.io.IOException;
import java.util.Map;

import com.rika.che.utils.calculate2.IValueHolder;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

public class ValueHolder2Serializer extends StdSerializer<IValueHolder> {

    protected ValueHolder2Serializer() {
        this(null);
    }

    private ValueHolder2Serializer(Class<IValueHolder> t) {
        super(t);
    }

    @Override
    public void serialize(IValueHolder valueHolder, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        jsonGenerator.writeStartObject();
        Map<String, Object> valueMap = valueHolder.values();
        for (Map.Entry<String, Object> entry : valueMap.entrySet()) {
            jsonGenerator.writeObjectField(entry.getKey(), entry.getValue());
        }
        jsonGenerator.writeEndObject();
    }
}
