package com.rika.che.utils.jackson.deserialize;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.rika.che.utils.calculate2.ValueHolder2;
import com.rika.che.utils.calculate2.ValueHolderMeta;
import com.rika.che.utils.Date2;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

public class ValueHolder2Deserializer extends StdDeserializer<ValueHolder2> {

    public ValueHolder2Deserializer() {
        this(null);
    }

    private ValueHolder2Deserializer(Class<?> vc) {
        super(vc);
    }

    @Override
    public ValueHolder2 deserialize(JsonParser p, DeserializationContext cxt) throws IOException {
        JsonNode treeNode = p.getCodec().readTree(p);
        Iterator<String> fieldNames = treeNode.fieldNames();
        List<String> fields = new ArrayList<>();
        while (fieldNames.hasNext()) {
            fields.add(fieldNames.next());
        }
        ValueHolderMeta valueHolderMeta = new ValueHolderMeta(fields.size());
        for (String field : fields) {
            JsonNode jsonNode = treeNode.get(field);
            if (jsonNode.isTextual()) {
                valueHolderMeta.addProperty(field, Date2.isLocalDatePattern(jsonNode.asText()) ? LocalDate.class : String.class);
            } else {
                valueHolderMeta.addProperty(field, BigDecimal.class);
            }
        }
        ValueHolder2 valueHolder = valueHolderMeta.generate();
        for (String field : fields) {
            JsonNode jsonNode = treeNode.get(field);
            if (valueHolder.getFieldType(field) == LocalDate.class) {
                valueHolder.setValue(field, Date2.parseLocalDate(jsonNode.asText()));
            } else if (valueHolder.getFieldType(field) == BigDecimal.class) {
                valueHolder.setValue(field, jsonNode.isNull() ? null : new BigDecimal(jsonNode.asText()));
            } else {
                valueHolder.setValue(field, jsonNode.asText());
            }
        }
        return valueHolder;
    }
}
