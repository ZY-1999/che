package com.rika.che.utils.export.valueobject;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;

import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.jspecify.annotations.Nullable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
@AllArgsConstructor
@SuppressWarnings({"unchecked", "rawtypes"})
public class DataColumn<T> {

    private String key;

    @Builder.Default
    private String title = "";

    @Nullable
    private List<DataColumn<T>> children;

    @Nullable
    private BiFunction<T, DataColumn<T>, Object> valueRenderer;

    @Nullable
    private Function<T, String> hyperlink;

    @Nullable
    private ColumnFormat format;

    private boolean forceString;

    @Nullable
    private List<String> dimensions;

    @Builder.Default
    private boolean dimensionAsPrefix = true;

    @Nullable
    private Float headerHeight;

    @Nullable
    private String headerNote;

    @Nullable
    private Boolean boldHeader;

    @Nullable
    private Color headerBackgroundColor;

    @Nullable
    private HorizontalAlignment headerAlignment;

    @Nullable
    private IndexedColors headerFontColor;

    @Nullable
    private Integer width;

    private boolean wrapText;

    @Nullable
    private HorizontalAlignment alignment;

    @Nullable
    private IndexedColors backgroundColor;

    @Nullable
    private BiFunction<T, DataColumn<T>, Color> dynamicBackgroundColor;

    @Nullable
    private BiFunction<T, DataColumn<T>, String> noteRenderer;

    private boolean mergeVertically;

    @Nullable
    private List<String> mergeGroupKeys;

    private boolean followFirstColumnMerge;

    private DataColumn() {
    }

    public static <T> DataColumn<T> hyperlink(String title, String key, Function<T, String> hyperlink) {
        DataColumnBuilder b = builder();
        b.title(title).key(key).hyperlink(hyperlink);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> valueRenderer(String key, BiFunction<T, DataColumn<T>, Object> valueRenderer) {
        DataColumnBuilder b = builder();
        b.key(key).valueRenderer(valueRenderer);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> noteRenderer(String key, BiFunction<T, DataColumn<T>, String> noteRenderer) {
        DataColumnBuilder b = builder();
        b.key(key).noteRenderer(noteRenderer);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> of(String key) {
        DataColumnBuilder b = builder();
        b.key(key);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> of(String title, String key) {
        DataColumnBuilder b = builder();
        b.title(title).key(key);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> headerNote(String title, String key, String headerNote) {
        DataColumnBuilder b = builder();
        b.title(title).key(key).headerNote(headerNote);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> dimension(String title, String key, List<String> dimensions) {
        DataColumnBuilder b = builder();
        b.title(title).key(key).dimensions(dimensions);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> dimension(String title, String key, boolean dimensionAsPrefix, List<String> dimensions) {
        DataColumnBuilder b = builder();
        b.title(title).key(key).dimensions(dimensions).dimensionAsPrefix(dimensionAsPrefix);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> dimension(String title, String key, String... dimensions) {
        DataColumnBuilder b = builder();
        b.title(title).key(key).dimensions(Arrays.asList(dimensions));
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> dimension(String title, String key, boolean dimensionAsPrefix, String... dimensions) {
        DataColumnBuilder b = builder();
        b.title(title).key(key).dimensionAsPrefix(dimensionAsPrefix).dimensions(Arrays.asList(dimensions));
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> of(String title, String key, ColumnFormat format) {
        DataColumnBuilder b = builder();
        b.title(title).key(key).format(format);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> valueRenderer(String title, String key, BiFunction<T, DataColumn<T>, Object> valueRenderer) {
        DataColumnBuilder b = builder();
        b.title(title).key(key).valueRenderer(valueRenderer);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> valueRenderer(String title, String key, BiFunction<T, DataColumn<T>, Object> valueRenderer, ColumnFormat format) {
        DataColumnBuilder b = builder();
        b.title(title).key(key).valueRenderer(valueRenderer).format(format);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> noteRenderer(String title, String key, BiFunction<T, DataColumn<T>, String> noteRenderer) {
        DataColumnBuilder b = builder();
        b.title(title).key(key).noteRenderer(noteRenderer);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> noteRenderer(String title, String key, BiFunction<T, DataColumn<T>, String> noteRenderer, ColumnFormat format) {
        DataColumnBuilder b = builder();
        b.title(title).key(key).noteRenderer(noteRenderer).format(format);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> of(String title, List<DataColumn<T>> children) {
        DataColumnBuilder b = builder();
        b.title(title).children(children);
        return (DataColumn<T>) b.build();
    }

    public static <T> DataColumn<T> of(String title, List<DataColumn<T>> children, String headerNote) {
        DataColumnBuilder b = builder();
        b.title(title).headerNote(headerNote).children(children);
        return (DataColumn<T>) b.build();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DataColumn<?> column = (DataColumn<?>) o;
        return Objects.equals(key, column.key) && Objects.equals(format, column.format);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, format);
    }
}
