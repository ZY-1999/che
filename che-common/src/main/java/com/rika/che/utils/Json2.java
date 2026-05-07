package com.rika.che.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class Json2 {

    private static final Logger log = LoggerFactory.getLogger(Json2.class);

    private static final String ISO_DATE_TIME = "yyyy-MM-dd HH:mm:ss";

    private static final JsonMapper MAPPER;

    static {
        SimpleDateFormat format = new SimpleDateFormat(ISO_DATE_TIME);
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(Date2.DATE_TIME_FORMATTER));
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(Date2.DATE_TIME_FORMATTER));
        javaTimeModule.addSerializer(LocalDate.class, new LocalDateSerializer(Date2.DATE_FORMATTER));
        javaTimeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(Date2.DATE_FORMATTER));
        javaTimeModule.addSerializer(LocalTime.class, new LocalTimeSerializer(Date2.TIME_FORMATTER));
        javaTimeModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer(Date2.TIME_FORMATTER));

        MAPPER = JsonMapper.builder()
                .enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .addModule(javaTimeModule)
                .defaultDateFormat(format)
                .serializationInclusion(JsonInclude.Include.NON_NULL)
                .build();
    }

    private Json2() {
    }

    public static JsonMapper mapper() {
        return MAPPER;
    }

    @Nullable
    public static String toJson(@Nullable Object obj) {
        if (obj == null) return null;
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize object to json", e);
            throw new RuntimeException(e);
        }
    }

    @Nullable
    public static <T> T toObject(@Nullable String json, Class<T> type) {
        if (Strings2.isBlank(json)) return null;
        try {
            return MAPPER.readValue(json, type);
        } catch (IOException e) {
            log.error("Failed to deserialize json to {}", type.getSimpleName(), e);
            throw new RuntimeException(e);
        }
    }

    @Nullable
    public static <T> T toObject(@Nullable String json, TypeReference<T> typeRef) {
        if (Strings2.isBlank(json)) return null;
        try {
            return MAPPER.readValue(json, typeRef);
        } catch (IOException e) {
            log.error("Failed to deserialize json", e);
            throw new RuntimeException(e);
        }
    }

    @Nullable
    public static <T> T toObject(@Nullable String json, JavaType javaType) {
        if (Strings2.isBlank(json)) return null;
        try {
            return MAPPER.readValue(json, javaType);
        } catch (IOException e) {
            log.error("Failed to deserialize json", e);
            throw new RuntimeException(e);
        }
    }

    @Nullable
    public static <T> T toObject(@Nullable byte[] src, Class<T> type) {
        try {
            return MAPPER.readValue(src, type);
        } catch (IOException e) {
            log.error("Failed to deserialize bytes to {}", type.getSimpleName(), e);
            throw new RuntimeException(e);
        }
    }

    @Nullable
    public static <T> List<T> toList(@Nullable String json, Class<T> elementType) {
        if (Strings2.isBlank(json)) return null;
        try {
            return MAPPER.readValue(json, getCollectionType(elementType));
        } catch (IOException e) {
            log.error("Failed to deserialize json to List<{}>", elementType.getSimpleName(), e);
            throw new RuntimeException(e);
        }
    }

    @Nullable
    public static <T> List<T> toList(@Nullable byte[] src, Class<T> elementType) {
        try {
            return MAPPER.readValue(src, getCollectionType(elementType));
        } catch (IOException e) {
            log.error("Failed to deserialize bytes to List<{}>", elementType.getSimpleName(), e);
            throw new RuntimeException(e);
        }
    }

    public static JavaType getCollectionType(Class<?>... elementClasses) {
        return MAPPER.getTypeFactory().constructParametricType(ArrayList.class, elementClasses);
    }

    public static JavaType getParametrizedType(Class<?> parametrized, Class<?>... elementClasses) {
        return MAPPER.getTypeFactory().constructParametricType(parametrized, elementClasses);
    }

    public static JavaType constructType(Type type) {
        return MAPPER.getTypeFactory().constructType(type);
    }

    @Nullable
    public static JsonNode readTree(@Nullable String json) {
        if (Strings2.isBlank(json)) return null;
        try {
            return MAPPER.readTree(json);
        } catch (JsonProcessingException e) {
            log.error("Failed to read json tree", e);
            throw new RuntimeException(e);
        }
    }

    public static boolean isValidJson(@Nullable String json) {
        if (Strings2.isBlank(json)) return false;
        try {
            return MAPPER.readTree(json) != null;
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    public static boolean isJsonObject(@Nullable String json) {
        if (Strings2.isBlank(json)) return false;
        try {
            JsonNode node = MAPPER.readTree(json);
            return node != null && node.isObject();
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    public static boolean isJsonArray(@Nullable String json) {
        if (Strings2.isBlank(json)) return false;
        try {
            JsonNode node = MAPPER.readTree(json);
            return node != null && node.isArray();
        } catch (JsonProcessingException e) {
            return false;
        }
    }
}
