package com.rika.che.utils.export.valueobject;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;

import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;

import com.rika.che.utils.valueHolder.IValueHolder;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
@AllArgsConstructor
public class DataColumn {

    // ---- 核心标识 ----

    private String key;

    private String title;

    private List<DataColumn> children;

    // ---- 数据提取 ----

    private BiFunction<IValueHolder, DataColumn, Object> valueRenderer;

    private Function<IValueHolder, String> hyperlink;

    private ColumnFormat format;

    private boolean forceString;

    private List<String> dimensions;

    @Builder.Default
    private boolean dimensionAsPrefix = true;

    // ---- header 样式 ----

    private Float headerHeight;

    private String headerNote;

    private Boolean boldHeader;

    private Color headerBackgroundColor;

    private HorizontalAlignment headerAlignment;

    private IndexedColors headerFontColor;

    // ---- 数据行样式 ----

    private Integer width;

    private boolean wrapText;

    private HorizontalAlignment alignment;

    private IndexedColors backgroundColor;

    private BiFunction<IValueHolder, DataColumn, Color> dynamicBackgroundColor;

    private BiFunction<IValueHolder, DataColumn, String> noteRenderer;

    // ---- 合并 ----

    private boolean mergeVertically;

    private List<String> mergeGroupKeys;

    private boolean followFirstColumnMerge;

    private DataColumn() {
    }

    public static DataColumn hyperlink(String title, String key, Function<IValueHolder, String> hyperlink) {
        return DataColumn.builder().title(title).key(key).hyperlink(hyperlink).build();
    }

    public static DataColumn valueRenderer(String key, BiFunction<IValueHolder, DataColumn, Object> valueRenderer) {
        return DataColumn.builder().key(key).valueRenderer(valueRenderer).build();
    }

    public static DataColumn noteRenderer(String key, BiFunction<IValueHolder, DataColumn, String> noteRenderer) {
        return DataColumn.builder().key(key).noteRenderer(noteRenderer).build();
    }

    public static DataColumn of(String key) {
        return DataColumn.builder().key(key).build();
    }

    public static DataColumn of(String title, String key) {
        return DataColumn.builder().title(title).key(key).build();
    }

    public static DataColumn headerNote(String title, String key, String headerNote) {
        return DataColumn.builder().title(title).key(key).headerNote(headerNote).build();
    }

    public static DataColumn dimension(String title, String key, List<String> dimensions) {
        return DataColumn.builder().title(title).key(key).dimensions(dimensions).build();
    }

    public static DataColumn dimension(String title, String key, boolean dimensionAsPrefix, List<String> dimensions) {
        return DataColumn.builder().title(title).key(key).dimensions(dimensions).dimensionAsPrefix(dimensionAsPrefix).build();
    }

    public static DataColumn dimension(String title, String key, String... dimensions) {
        return DataColumn.builder().title(title).key(key).dimensions(Arrays.asList(dimensions)).build();
    }

    public static DataColumn dimension(String title, String key, boolean dimensionAsPrefix, String... dimensions) {
        return DataColumn.builder().title(title).key(key).dimensionAsPrefix(dimensionAsPrefix).dimensions(Arrays.asList(dimensions)).build();
    }

    public static DataColumn of(String title, String key, ColumnFormat format) {
        return DataColumn.builder().title(title).key(key).format(format).build();
    }

    public static DataColumn valueRenderer(String title, String key, BiFunction<IValueHolder, DataColumn, Object> valueRenderer) {
        return DataColumn.builder().title(title).key(key).valueRenderer(valueRenderer).build();
    }

    public static DataColumn valueRenderer(String title, String key, BiFunction<IValueHolder, DataColumn, Object> valueRenderer, ColumnFormat format) {
        return DataColumn.builder().title(title).key(key).valueRenderer(valueRenderer).format(format).build();
    }

    public static DataColumn noteRenderer(String title, String key, BiFunction<IValueHolder, DataColumn, String> noteRenderer) {
        return DataColumn.builder().title(title).key(key).noteRenderer(noteRenderer).build();
    }

    public static DataColumn noteRenderer(String title, String key, BiFunction<IValueHolder, DataColumn, String> noteRenderer, ColumnFormat format) {
        return DataColumn.builder().title(title).key(key).noteRenderer(noteRenderer).format(format).build();
    }

    public static DataColumn of(String title, List<DataColumn> children) {
        return DataColumn.builder().title(title).children(children).build();
    }

    public static DataColumn of(String title, List<DataColumn> children, String headerNote) {
        return DataColumn.builder().title(title).headerNote(headerNote).children(children).build();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DataColumn column = (DataColumn) o;
        return Objects.equals(key, column.key) && Objects.equals(format, column.format);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, format);
    }
}
