# Export JavaBean & Record 支持

## 背景

当前导出模块 (`Export2`) 仅支持 `IValueHolder` 作为数据源。需要扩展为同时支持 JavaBean（getter 反射）和 record class（component accessor），使调用方能直接传入 `List<?>` 导出。

## 目标

- Export2 入口方法添加泛型 `<T>`，调用方保留类型安全：`<T> export(String, List<DataColumn>, List<T>)`
- DataColumn 内部的 function 签名添加泛型 `<T>`，保留类型安全
- 内部统一先将 `List<T>` 整体转换为 `List<ValueProvider>` 后再处理，而非逐元素包装
- 现有 `IValueHolder` 相关 API 完全保持向后兼容

## 设计

### 1. ValueProvider 接口

路径：`com.rika.che.utils.export.valueprovider.ValueProvider`

```java
public interface ValueProvider {
    Object getValue(String key);
}
```

极简接口，仅提供按 key 取值能力。导出流程不依赖 `getFields()` / `setValue()` 等方法。

### 2. 适配器实现

路径：`com.rika.che.utils.export.valueprovider.*`

| 类 | 职责 |
|---|---|
| `ValueHolderValueProvider` | 包装 `IValueHolder`，委托 `getValue(key)` |
| `JavaBeanValueProvider` | 通过 getter 反射取值，key 映射到 getter 方法名（如 `name` → `getName()`），同一 class 的 PropertyDescriptor 缓存 |
| `RecordValueProvider` | 通过 `Class.getRecordComponents()` 获取组件，key 匹配组件名，调用 accessor 方法 |
| `ValueProviderFactory` | 根据对象类型选择适配器：`IValueHolder` → ValueHolder, `isRecord()` → Record, 其他 → JavaBean |

### 3. DataColumn 函数签名变更 — 带泛型

DataColumn 类自身添加泛型参数 `<T>`，使回调函数保留类型安全：

```java
// 之前
BiFunction<IValueHolder, DataColumn, Object> valueRenderer;
Function<IValueHolder, String> hyperlink;
BiFunction<IValueHolder, DataColumn, Color> dynamicBackgroundColor;
BiFunction<IValueHolder, DataColumn, String> noteRenderer;

// 之后 — 泛型 T 代替 IValueHolder
public class DataColumn<T> {
    BiFunction<T, DataColumn<T>, Object> valueRenderer;
    Function<T, String> hyperlink;
    BiFunction<T, DataColumn<T>, Color> dynamicBackgroundColor;
    BiFunction<T, DataColumn<T>, String> noteRenderer;
}
```

DataColumn 的静态工厂方法同步添加泛型。现有调用方的 lambda 参数从 `IValueHolder` 改为对应的具体类型即可享受类型推断。

`children` 字段类型变为 `List<DataColumn<T>>`，保持一致性。

### 4. 入口方法添加泛型

Export2 的入口方法使用 `<T>` 泛型，保留调用方类型安全：

```java
public <T> SXSSFWorkbook export(String sheetName, List<DataColumn<T>> columns, List<T> data)
public <T> SXSSFWorkbook export(String sheetName, List<DataColumn<T>> columns, List<T> data, ExportConfig config)
public <T> void export(SXSSFWorkbook workbook, String sheetName, List<DataColumn<T>> columns, List<T> data)
public <T> void export(SXSSFWorkbook workbook, String sheetName, List<DataColumn<T>> columns, List<T> data, ExportConfig config)
```

### 5. 统一预转换

`export0` 入口处统一将 `List<T>` 整体转换为 `List<ValueProvider>`：

```java
private <T> void export0(SXSSFWorkbook workbook, List<DataColumn<T>> dataColumns,
                          String sheetName, List<T> data, ExportConfig exportConfig) {
    // 统一预转换
    List<ValueProvider> providers = ValueProviderFactory.createAll(data);
    // 后续链路全部使用 List<ValueProvider>
    exportWithProviders(workbook, dataColumns, sheetName, providers, exportConfig);
}
```

`ValueProviderFactory.createAll(List<?>)` 内部：
1. 若第一个元素是 `IValueHolder` → 返回 `ValueHolderValueProvider` 包装列表
2. 若是 `isRecord()` → 返回 `RecordValueProvider` 包装列表
3. 其他 → 返回 `JavaBeanValueProvider` 包装列表

后续 `mergeVerticalCellIfNeeded`、`RowWriter.write` 等全部基于 `List<ValueProvider>` 运行，不再感知原始数据类型。

### 6. 内部链路变更

内部所有 `IValueHolder` 参数替换为 `ValueProvider`：

| 类 | 变更 |
|---|---|
| `Export2` | 新增 `<T>` 泛型重载方法；`export0` 接受 `List<T>`，入口统一调用 `ValueProviderFactory.createAll()` 预转换为 `List<ValueProvider>` |
| `RowWriter.write` | `IValueHolder` → `ValueProvider` |
| `RowWritePolicy` 接口 | `IValueHolder` → `ValueProvider` |
| `DefaultRowWritePolicy` | 同步 |
| `CellProcessor` / `CellProcessorChain` | `IValueHolder` → `ValueProvider` |
| `SetCellValueProcessor` | 同步 |
| `SetCellStyleProcessor` | 同步 |
| `CellCommentProcessor` | 同步 |
| `ExportValueProcessorChain` | `IValueHolder` → `ValueProvider` |
| `SimpleValueExtractProcessor` | 通过 `ValueProvider.getValue()` 取值 |
| `ExportValueContext` | `IValueHolder` 字段 → `ValueProvider` |
| `CellStyleContext` | `IValueHolder` 字段 → `ValueProvider` |
| `Export2.mergeVerticalCellIfNeeded` | 参数改为 `List<ValueProvider>` |

### 7. 向后兼容

所有现有 `Export2.export(... List<? extends IValueHolder> ...)` 方法保持不变，内部委托给新的泛化方法。现有调用方无需任何改动。

### 8. 不涉及的变更

- `IValueHolder` 接口不变
- `ValueHolder` 实现不变
- DataColumn 语义（key/title/children/merge/dimension）不变
- POI 相关逻辑（header 创建、样式、宽度等）不变

## 数据流

```
Export2.export(sheetName, columns, data)    // <T> List<T>
  → export0(workbook, columns, sheetName, data, config)
    → List<ValueProvider> providers = ValueProviderFactory.createAll(data)  // 统一预转换
    → mergeVerticalCellIfNeeded(sheet, providers, leafColumns)
    → for (ValueProvider provider : providers)
        RowWriter.write(provider, RowStage.NORMAL)
          → DefaultRowWritePolicy.write(ctx, provider, stage)
            → CellProcessorChain.applyCellProcessor(cell, column, provider)
              → ExportValueProcessorChain.applyExportValueProcessors(column, provider, colIndex)
                → provider.getValue(column.getKey())  // 统一取值
```

## 调用示例

```java
// JavaBean — 泛型推断为 UserDTO
List<DataColumn<UserDTO>> columns = List.of(
    DataColumn.of("姓名", "name"),
    DataColumn.of("年龄", "age")
);
List<UserDTO> users = ...;
SXSSFWorkbook wb = Export2.export("用户", columns, users);

// Record — 泛型推断为 UserRecord
List<UserRecord> records = ...;
SXSSFWorkbook wb = Export2.export("用户", columns, records);

// IValueHolder（完全兼容，现有 API 不变）
List<DataColumn<ValueHolder>> columns2 = List.of(...);
List<ValueHolder> holders = ...;
SXSSFWorkbook wb = Export2.export("用户", columns2, holders);
```
